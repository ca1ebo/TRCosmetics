# 확인한 공식 API 소스

2026-09-30에 공식 저장소를 직접 확인했습니다. `api-reference/src/main/java`는 아래 저장소의 Java 소스를 수정 없이 복사한 컴파일/테스트 전용 참조 모듈입니다.

## MagicCosmetics

- 저장소: https://github.com/FrancoBM12/API-MagicCosmetics
- 고정 커밋: `a408eec798992390ebe18b911e002e97346ec878`
- 소스: https://github.com/FrancoBM12/API-MagicCosmetics/tree/a408eec798992390ebe18b911e002e97346ec878/src/main/java
- `com.francobm.magicosmetics.api.Cosmetic`: `public static Cosmetic getCosmetic(String id)`
- `com.francobm.magicosmetics.api.MagicAPI`: `public static boolean hasCosmetic(Player player, String cosmeticId)`
- `com.francobm.magicosmetics.cache.PlayerData`: `public static PlayerData getPlayer(OfflinePlayer player)`
- `com.francobm.magicosmetics.cache.PlayerData`: `public void addCosmetic(Cosmetic cosmetic)`

## ItemsAdder

- 저장소: https://github.com/LoneDev6/API-ItemsAdder
- 태그: `3.6.1`
- 커밋: `54f2155f91dd6df5023ccc17d6f11c7f80c1bcd6`
- 소스: https://github.com/LoneDev6/API-ItemsAdder/blob/3.6.1/src/main/java/dev/lone/itemsadder/api/CustomStack.java
- `dev.lone.itemsadder.api.CustomStack`: `public static CustomStack byItemStack(ItemStack itemStack)` (nullable)
- `public String getNamespace()`
- `public String getId()`
- `public String getNamespacedID()`
- `public String getDisplayName()`

참고 공식 사용 문서: https://wiki.itemsadder.com/developers/java-api/examples/

공개 API의 예외를 던지는 참고용 메서드는 서버에서 실행하면 안 됩니다. 두 API 패키지가 최종 TRCosmetics JAR에 포함되지 않도록 `compileOnly`로 연결했습니다. 서버에는 기존 ItemsAdder/MagicCosmetics 플러그인이 필요합니다.
