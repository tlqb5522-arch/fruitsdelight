# Fruits Delight — bản port Fabric 26.3 (không chính thức)

Mod gốc: [Minecraft-LightLand/FruitsDelight](https://github.com/Minecraft-LightLand/FruitsDelight) (nhánh 1.21, NeoForge), giấy phép LGPL-2.1 — bản port giữ nguyên giấy phép.

## Build
- Cần `libs/FarmersDelight-26.3-3.6.31+refabricated.jar` (chép từ dự án Expanded Delight).
- Gradle wrapper chép từ Expanded Delight (Loom 1.19 cần Gradle mới).
- `gradlew build`

## Khác bản gốc
- Bỏ Registrate/L2 (đăng ký thẳng bằng Fabric), dữ liệu đã sinh sẵn được chuyển sang định dạng 26.3 bằng `tools/port_res.py`, `tools/gen_items.py`, `tools/gen_vi.py`.
- Bỏ tương thích Create, Botany Pots, Serene Seasons, Diet, Thirst, JEI.
- Chưa port: vạc mứt/thạch (vẫn làm mứt bằng nồi nấu), hiệu ứng Chát/Trượt/Thu nhỏ, khối mứt dính thạch khi dùng pít-tông.
- Cấu hình: `config/fruitsdelight.properties`.
