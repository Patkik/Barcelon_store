package com.example.barcelonastore.network;

import com.google.gson.annotations.SerializedName;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface PayMongoService {
    @POST("v1/links")
    Call<PayMongoResponse> createPaymentLink(
        @Header("Authorization") String auth,
        @Body PayMongoRequest body
    );

    class PayMongoRequest {
        @SerializedName("data")
        public Data data;

        public PayMongoRequest(long amount, String description) {
            this.data = new Data();
            this.data.attributes = new Attributes();
            this.data.attributes.amount = amount;
            this.data.attributes.description = description;
        }

        public static class Data {
            @SerializedName("attributes")
            public Attributes attributes;
        }

        public static class Attributes {
            @SerializedName("amount")
            public long amount; // in cents (e.g., 100.00 PHP = 10000)
            @SerializedName("description")
            public String description;
        }
    }

    class PayMongoResponse {
        @SerializedName("data")
        public Data data;

        public static class Data {
            @SerializedName("attributes")
            public Attributes attributes;
        }

        public static class Attributes {
            @SerializedName("checkout_url")
            public String checkoutUrl;
            @SerializedName("status")
            public String status;
        }
    }
}
