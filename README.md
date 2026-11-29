# VoidTitle Plugin (1.0.0) - Void BoxPvP

Plugin Java rieng cho he thong **Title, Quest 4 Trang, Nang Sao (★ -> ★★★), Mastery, Crafting Manh Co Ngu & Eclipse Monarch (Set XV)** tren server **Void BoxPvP** (`voidmc.lumine.asia`).

## Cach lay file `VoidTitle-1.0.0.jar` nhanh nhat (2 cach)

### Cach 1: Build tu dong tren GitHub (Khong can cai gi tren may)
1. Tao 1 repository moi tren GitHub (Public hoac Private deu duoc).
2. Upload toan bo file trong thu muc `VoidTitle/` nay len repository do.
3. Vao tab **Actions** -> chon **Build VoidTitle JAR** -> tai file **`VoidTitle-1.0.0.jar`** o muc **Artifacts**.

### Cach 2: Build truc tiep tren may tinh
1. Cai **JDK 21** va **Maven**.
2. Chay file `build.bat` (Windows) hoac lenh `mvn clean package` (Linux/macOS).
3. Lay file `target/VoidTitle-1.0.0.jar` bo vao thu muc `plugins/` cua server.

## Cau hinh da tich hop san (`config.yml`)
- **7 Rank Title:** VIP (20.000đ), MVP (50.000đ), Legendary (100.000đ), God (200.000đ), Celestial (300.000đ), Cosmic (400.000đ), Void (500.000đ).
- **26 Danh hieu & 4 Trang GUI:** Day du chi so HP, % Sat thuong, hut tim, hoi tim khi kill, giam sat thuong mau thap, Haste 1, Speed 1.
- **Nocturne Emperor (Trang 4):** 30 Totem, 80.000 Block, 100 Loi thien thach, 200 Kill.
- **Eclipse Monarch Sieu VIP (Trang 4):** 60 Totem, 150.000 Block, 200 Loi thien thach, 350 Kill + So huu Set 15 (XV).
- **Nang cap sao (`/title upgrade`):** Cap 1★ -> 3★ (+8 HP & +3% DMG moi sao).
- **Mastery tich luy (`/title mastery`):** Moc 5 / 10 / 15 / 20 danh hieu cong buff vinh vien + hao quang hat.
- **Che tao bi mat (`/title craft`):** Gom 50 Manh Co Ngu -> ghep danh hieu `[ʀᴜɴᴇꜰᴏʀɢᴇᴅ]`.
