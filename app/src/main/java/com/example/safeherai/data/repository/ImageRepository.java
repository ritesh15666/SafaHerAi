package com.example.safeherai.data.repository;

import android.content.Context;
import android.util.Log;

import com.example.safeherai.data.model.ProtectedImage;
import com.example.safeherai.data.model.VerifyResult;
import com.example.safeherai.data.network.ApiClient;
import com.example.safeherai.data.network.ApiService;

import java.io.File;
import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ImageRepository {
    private static final String TAG = "ImageRepository";
    private final ApiService apiService;

    public ImageRepository(Context context) {
        apiService = ApiClient.getApiService(context);
    }

    public interface RepositoryCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }

    private String parseErrorBody(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                String errorJson = response.errorBody().string();
                Log.e(TAG, "Server error body: " + errorJson);
                return "Error (" + response.code() + "): " + errorJson;
            }
        } catch (IOException e) {
            Log.e(TAG, "Failed to parse error body", e);
        }
        return "Server error: HTTP " + response.code() + " " + response.message();
    }

    private String getReadableExceptionMessage(Throwable t) {
        Log.e(TAG, "Network exception", t);
        if (t instanceof SocketTimeoutException) {
            return "Connection timed out. The backend server (Render) may be waking up from cold start or processing a large image. Please try again.";
        } else if (t instanceof UnknownHostException) {
            return "Unable to connect to server. Please check your internet connection.";
        } else if (t instanceof ConnectException) {
            return "Connection refused. The server may be offline.";
        }
        return "Network error: " + (t.getMessage() != null ? t.getMessage() : "Unknown error");
    }

    public void protectImage(File file, boolean visibleWatermark, boolean invisibleWatermark, boolean ownershipFingerprint,
                             boolean removeMetadata, String protectionStrength,
                             RepositoryCallback<ProtectedImage> callback) {
        RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
        MultipartBody.Part body = MultipartBody.Part.createFormData("file", file.getName(), requestFile);

        RequestBody visibleBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(visibleWatermark));
        RequestBody invisibleBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(invisibleWatermark));
        RequestBody fingerprintBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(ownershipFingerprint));
        RequestBody removeMetaBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(removeMetadata));
        RequestBody strengthBody = RequestBody.create(MediaType.parse("text/plain"), protectionStrength);

        apiService.protectImage(body, visibleBody, invisibleBody, fingerprintBody, removeMetaBody, strengthBody)
                .enqueue(new Callback<ProtectedImage>() {
                    @Override
                    public void onResponse(Call<ProtectedImage> call, Response<ProtectedImage> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            callback.onSuccess(response.body());
                        } else {
                            callback.onError(parseErrorBody(response));
                        }
                    }

                    @Override
                    public void onFailure(Call<ProtectedImage> call, Throwable t) {
                        callback.onError(getReadableExceptionMessage(t));
                    }
                });
    }

    public void listImages(RepositoryCallback<List<ProtectedImage>> callback) {
        apiService.listImages().enqueue(new Callback<List<ProtectedImage>>() {
            @Override
            public void onResponse(Call<List<ProtectedImage>> call, Response<List<ProtectedImage>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(parseErrorBody(response));
                }
            }

            @Override
            public void onFailure(Call<List<ProtectedImage>> call, Throwable t) {
                callback.onError(getReadableExceptionMessage(t));
            }
        });
    }

    public void getImageDetails(String protectionId, RepositoryCallback<ProtectedImage> callback) {
        apiService.getImageDetails(protectionId).enqueue(new Callback<ProtectedImage>() {
            @Override
            public void onResponse(Call<ProtectedImage> call, Response<ProtectedImage> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(parseErrorBody(response));
                }
            }

            @Override
            public void onFailure(Call<ProtectedImage> call, Throwable t) {
                callback.onError(getReadableExceptionMessage(t));
            }
        });
    }

    public void verifyImage(String protectionId, RepositoryCallback<VerifyResult> callback) {
        apiService.verifyImage(protectionId).enqueue(new Callback<VerifyResult>() {
            @Override
            public void onResponse(Call<VerifyResult> call, Response<VerifyResult> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(parseErrorBody(response));
                }
            }

            @Override
            public void onFailure(Call<VerifyResult> call, Throwable t) {
                callback.onError(getReadableExceptionMessage(t));
            }
        });
    }

    public void deleteImage(String protectionId, RepositoryCallback<Void> callback) {
        apiService.deleteImage(protectionId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError(parseErrorBody(response));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                callback.onError(getReadableExceptionMessage(t));
            }
        });
    }
}
