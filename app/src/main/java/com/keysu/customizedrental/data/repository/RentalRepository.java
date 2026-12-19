package com.keysu.customizedrental.data.repository;

import android.content.Context;
import android.text.TextUtils;

import androidx.lifecycle.LiveData;

import com.keysu.customizedrental.R;
import com.keysu.customizedrental.data.local.AppDatabase;
import com.keysu.customizedrental.data.local.ChatMessageDao;
import com.keysu.customizedrental.data.local.ChatMessageEntity;
import com.keysu.customizedrental.data.local.FavoriteHouseDao;
import com.keysu.customizedrental.data.local.FavoriteHouseEntity;
import com.keysu.customizedrental.data.local.SearchHistoryDao;
import com.keysu.customizedrental.data.local.SearchHistoryEntity;
import com.keysu.customizedrental.entity.HouseList;
import com.keysu.customizedrental.entity.LandlordConversation;
import com.keysu.customizedrental.entity.Msg;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class RentalRepository {

    private static volatile RentalRepository INSTANCE;

    private final SearchHistoryDao searchHistoryDao;
    private final FavoriteHouseDao favoriteHouseDao;
    private final ChatMessageDao chatMessageDao;
    private final List<HouseList> allHouses;
    private final List<LandlordConversation> defaultLandlords;

    private static final String[] DEFAULT_HISTORY = {
            "地铁三号线", "地铁四号线", "地铁六号线", "地铁十三号线",
            "地铁二十一号线", "地铁广佛线", "科学城", "大学城",
            "萝岗", "增城", "花都", "广州南站", "广州东站", "猎德", "珠村"
    };

    private RentalRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.searchHistoryDao = db.searchHistoryDao();
        this.favoriteHouseDao = db.favoriteHouseDao();
        this.chatMessageDao = db.chatMessageDao();

        this.allHouses = Collections.unmodifiableList(Arrays.asList(
                new HouseList(R.mipmap.h1, "白云区泰村镇", "55m²", "卡顿大酒店，陈田花园，精装一室一厅", "2年", 1600, false),
                new HouseList(R.mipmap.h2, "白云区云翔路", "75m²", "白云山风景区，南方医院，南北通透", "1.5年", 2000, true),
                new HouseList(R.mipmap.h3, "白云区沙太北路", "90m²", "广州誉德莱国际学校，天健家具装饰广场", "1年", 2600, true),
                new HouseList(R.mipmap.h4, "白云区同和路", "120m²", "中大附属外国语小学，南湖游乐园，三室两厅", "3年", 4000, true),
                new HouseList(R.mipmap.h5, "海珠区西碌北大街", "88m²", "广州协佳医院，近地铁口，拎包入住", "2年", 2100, true),
                new HouseList(R.mipmap.h1, "天河区猎德大道", "45m²", "珠江新城商圈，独立卫浴单间", "1年", 2800, false),
                new HouseList(R.mipmap.h2, "越秀区东风东路", "68m²", "地铁一号线旁，采光充足，家电齐全", "2年", 3200, false),
                new HouseList(R.mipmap.h3, "番禺区大学城北", "95m²", "近地铁四号线，安静宜居三房", "1年", 2900, true),
                new HouseList(R.mipmap.h4, "黄埔区科学城开泰大道", "110m²", "地铁二十一号线，次新电梯房", "2年", 3500, false)
        ));

        this.defaultLandlords = Collections.unmodifiableList(Arrays.asList(
                new LandlordConversation(1, "房东1", R.mipmap.f1, "什么时候过来看看？", "19:31"),
                new LandlordConversation(2, "房东2", R.mipmap.f2, "来我这！便宜又实惠！", "18:45"),
                new LandlordConversation(3, "房东3", R.mipmap.f3, "付一压三！至少租三个月！", "17:20"),
                new LandlordConversation(4, "房东4", R.mipmap.f4, "这套采光很好，随时可以看房。", "16:10"),
                new LandlordConversation(5, "房东5", R.mipmap.f5, "长租价格可以再商量。", "14:05"),
                new LandlordConversation(6, "房东6", R.mipmap.f6, "可以给你便宜点！", "昨天")
        ));
    }

    public static RentalRepository getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (RentalRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new RentalRepository(context.getApplicationContext());
                }
            }
        }
        return INSTANCE;
    }

    public List<HouseList> getAllHouses() {
        return new ArrayList<>(allHouses);
    }

    public List<HouseList> filterHouses(String area, String acreageRange, String keyword) {
        List<HouseList> result = new ArrayList<>();
        for (HouseList house : allHouses) {
            if (!matchesArea(house, area)) {
                continue;
            }
            if (!matchesAcreage(house, acreageRange)) {
                continue;
            }
            if (!matchesKeyword(house, keyword)) {
                continue;
            }
            result.add(house);
        }
        return result;
    }

    private boolean matchesArea(HouseList house, String area) {
        if (TextUtils.isEmpty(area) || "全部区域".equals(area) || "区域".equals(area)) {
            return true;
        }
        return house.getHouseAddress() != null && house.getHouseAddress().contains(area);
    }

    private boolean matchesAcreage(HouseList house, String acreageRange) {
        if (TextUtils.isEmpty(acreageRange) || "不限面积".equals(acreageRange) || "面积".equals(acreageRange)) {
            return true;
        }
        double sqm = parseAcreage(house.getHouseAcreage());
        if (sqm < 0) {
            return true;
        }
        if ("50m²以下".equals(acreageRange)) {
            return sqm < 50;
        } else if ("50-80m²".equals(acreageRange)) {
            return sqm >= 50 && sqm < 80;
        } else if ("80-100m²".equals(acreageRange)) {
            return sqm >= 80 && sqm <= 100;
        } else if ("100m²以上".equals(acreageRange)) {
            return sqm > 100;
        }
        return true;
    }

    private boolean matchesKeyword(HouseList house, String keyword) {
        if (TextUtils.isEmpty(keyword)) {
            return true;
        }
        String k = keyword.trim();
        return (house.getHouseAddress() != null && house.getHouseAddress().contains(k))
                || (house.getHouseIntro() != null && house.getHouseIntro().contains(k));
    }

    private double parseAcreage(String raw) {
        if (TextUtils.isEmpty(raw)) {
            return -1;
        }
        String digits = raw.replaceAll("[^0-9.]", "");
        if (TextUtils.isEmpty(digits)) {
            return -1;
        }
        try {
            return Double.parseDouble(digits);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // --- Favorites ---

    public LiveData<List<FavoriteHouseEntity>> observeFavorites() {
        return favoriteHouseDao.observeAll();
    }

    public LiveData<Boolean> observeIsFavorite(String houseAddress) {
        return favoriteHouseDao.observeIsFavorite(houseAddress);
    }

    public void toggleFavorite(HouseList house) {
        if (house == null || TextUtils.isEmpty(house.getHouseAddress())) {
            return;
        }
        AppDatabase.IO_EXECUTOR.execute(() -> {
            if (favoriteHouseDao.isFavoriteSync(house.getHouseAddress())) {
                favoriteHouseDao.deleteByAddress(house.getHouseAddress());
            } else {
                favoriteHouseDao.insert(FavoriteHouseEntity.fromHouse(house));
            }
        });
    }

    // --- Search History ---

    public LiveData<List<SearchHistoryEntity>> observeSearchHistory() {
        return searchHistoryDao.observeAll();
    }

    public void seedSearchHistoryIfEmpty() {
        AppDatabase.IO_EXECUTOR.execute(() -> {
            if (searchHistoryDao.countSync() == 0) {
                List<SearchHistoryEntity> initial = new ArrayList<>();
                long now = System.currentTimeMillis();
                for (int i = 0; i < DEFAULT_HISTORY.length; i++) {
                    initial.add(new SearchHistoryEntity(DEFAULT_HISTORY[i], now - i * 1000L));
                }
                searchHistoryDao.insertAll(initial);
            }
        });
    }

    public void saveSearchKeyword(String keyword) {
        if (TextUtils.isEmpty(keyword) || TextUtils.isEmpty(keyword.trim())) {
            return;
        }
        final String clean = keyword.trim();
        AppDatabase.IO_EXECUTOR.execute(() ->
                searchHistoryDao.insert(new SearchHistoryEntity(clean, System.currentTimeMillis()))
        );
    }

    public void clearSearchHistory() {
        AppDatabase.IO_EXECUTOR.execute(searchHistoryDao::clearAll);
    }

    // --- Landlords & Chat ---

    public List<LandlordConversation> getDefaultLandlords() {
        return new ArrayList<>(defaultLandlords);
    }

    public int getLandlordAvatarRes(int landlordId) {
        for (LandlordConversation c : defaultLandlords) {
            if (c.getId() == landlordId) {
                return c.getAvatarRes();
            }
        }
        return R.mipmap.f1;
    }

    public LiveData<List<ChatMessageEntity>> observeAllChatMessages() {
        return chatMessageDao.observeAllMessages();
    }

    public LiveData<List<ChatMessageEntity>> observeChatMessages(int landlordId) {
        return chatMessageDao.observeByLandlord(landlordId);
    }

    public void ensureInitialChatMessages(int landlordId) {
        AppDatabase.IO_EXECUTOR.execute(() -> {
            if (chatMessageDao.countForLandlordSync(landlordId) == 0) {
                String greeting = "您好，这套房源目前可随时看房。";
                for (LandlordConversation c : defaultLandlords) {
                    if (c.getId() == landlordId) {
                        greeting = c.getLastMessage();
                        break;
                    }
                }
                long now = System.currentTimeMillis();
                chatMessageDao.insert(new ChatMessageEntity(landlordId, greeting, Msg.type_received, now - 1000L));
            }
        });
    }

    public void sendChatMessage(int landlordId, String content) {
        if (TextUtils.isEmpty(content) || TextUtils.isEmpty(content.trim())) {
            return;
        }
        final String text = content.trim();
        AppDatabase.IO_EXECUTOR.execute(() ->
                chatMessageDao.insert(new ChatMessageEntity(landlordId, text, Msg.type_sent, System.currentTimeMillis()))
        );
    }
}
