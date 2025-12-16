// ApiService.java
package com.example.da.Api;

import com.example.da.model.Ban;
import com.example.da.model.BanDat;
import com.example.da.model.CheckoutRequest;
import com.example.da.model.CloseTableRequest;
import com.example.da.model.DonMonResponse;
import com.example.da.model.DonMonWithItems;
import com.example.da.model.MonAn;
import com.example.da.model.NguoiDung;
import com.example.da.model.OrderDetailsBulkRequest;
import com.example.da.model.OrderRequest;
import com.example.da.model.SdtRequest;
import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    @GET("thucdon")
    Call<List<MonAn>> getMenu();
    @POST("donmon")
    Call<DonMonResponse> createOrder(@Body OrderRequest body);
    @POST("chitietdon/bulk")
    Call<Void> createOrderDetails(@Body OrderDetailsBulkRequest body);
    @GET("bans/{id}")
    Call<Ban> getBanById(@Path("id") int id);
    @GET("donmon/taicho/{so_ban}")
    Call<List<DonMonWithItems>> getOrdersByTable(@Path("so_ban") int soBan);
    @POST("bans/checkout")
    Call<Void> checkoutTable(@Body CheckoutRequest request);
    @POST("bans/close-table")
    Call<Void> closeTable(@Body CloseTableRequest req);
    @POST("donmon/{id}/cancel")
    Call<Void> cancelOrder(@Path("id") int maDon);
    @POST("chitietdon/{ma_don}/{ma_mon}/cancel")
    Call<Void> cancelOrderItem(
            @Path("ma_don") int maDon,
            @Path("ma_mon") int maMon
    );
    @POST("nguoidung/dangky-sdt")
    Call<NguoiDung>dangKyBangSdt(@Body SdtRequest sdtBody);
    @GET("bandat")
    Call<List<BanDat>> getNearestBooking(
            @Query("sort") String sort,
            @Query("from") String fromTime,
            @Query("to") String toTime);
    @GET("donmon/{ma_don}")
    Call<DonMonWithItems> getDonMonById(@Path("ma_don") int maDon);
}
