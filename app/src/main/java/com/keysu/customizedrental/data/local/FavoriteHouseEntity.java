package com.keysu.customizedrental.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.keysu.customizedrental.entity.HouseList;

@Entity(tableName = "favorite_houses")
public class FavoriteHouseEntity {

    @PrimaryKey
    @NonNull
    public String houseAddress;

    public int headImage;
    public String houseAcreage;
    public String houseIntro;
    public String rentalYears;
    public float price;
    public boolean isAgency;
    public long savedAt;

    public FavoriteHouseEntity(@NonNull String houseAddress, int headImage, String houseAcreage,
                               String houseIntro, String rentalYears, float price,
                               boolean isAgency, long savedAt) {
        this.houseAddress = houseAddress;
        this.headImage = headImage;
        this.houseAcreage = houseAcreage;
        this.houseIntro = houseIntro;
        this.rentalYears = rentalYears;
        this.price = price;
        this.isAgency = isAgency;
        this.savedAt = savedAt;
    }

    public static FavoriteHouseEntity fromHouse(HouseList house) {
        return new FavoriteHouseEntity(
                house.getHouseAddress(),
                house.getHeadImage(),
                house.getHouseAcreage(),
                house.getHouseIntro(),
                house.getRentalYears(),
                house.getPrice(),
                house.getIsAgency(),
                System.currentTimeMillis()
        );
    }

    public HouseList toHouse() {
        return new HouseList(headImage, houseAddress, houseAcreage, houseIntro, rentalYears, price, isAgency);
    }
}
