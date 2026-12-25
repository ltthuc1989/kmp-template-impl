# Bàn giao: dịch 24 listing / 23 ngôn ngữ

Viết ngày 2026-12-24, nhánh `ads`, trên commit `d3c2906`. Đã commit trên nhánh `ads` ngày 2026-12-25, chưa push.

## Việc của phiên sau

Dùng Chrome đối chiếu bản dịch và luật ngôn ngữ với nguồn thật. Tới giờ mọi luật và bản dịch đều dựa trên
kiến thức của model; người dịch và người soát cùng một họ model nên có thể bỏ sót giống nhau.

**Cả 23 ngôn ngữ đã dịch xong (2026-12-25)**, đều đã đối chiếu với style guide của Microsoft trừ `en`; riêng `bn` chỉ đối chiếu ngữ pháp vì guide
viết cho Ấn Độ.

### Bước 0: Chrome

Phiên trước không có công cụ `mcp__claude-in-chrome__*` nào. Tìm bằng ToolSearch trước; nếu vẫn không có thì báo
người dùng bật tiện ích rồi dừng, đừng thay bằng cách khác mà ghi là "đã đối chiếu".

### Bước 1: đối chiếu luật ngôn ngữ

Nguồn cần đọc:
- Microsoft style guide: <https://learn.microsoft.com/en-us/globalization/reference/microsoft-style-guides>
  (link tải PDF từng bị từ chối quyền ở phiên trước)
- Mozilla: <https://www.github.com/mozilla-l10n/styleguides/blob/main/docs/mozilla_general/README.md>
- ProZ (từng trả 403): <https://www.proz.com/forum/machine_translation_mt/344947-%22proofreading%22_you_say.html>

Đối chiếu từng dòng trong `~/.claude/skills/translate-verify/references/locales.md`, làm `id`, `ar`, `es`, `vi` trước.
Đúng thì ghi "đã đối chiếu <ngày>" kèm link; sai thì sửa luật, rồi rà lại các câu dính luật đó. Chưa đọc được nguồn
thì để nguyên chữ "chưa đối chiếu".

### Bước 2: đối chiếu bản dịch với app thật trên Play

Mở `https://play.google.com/store/search?q=<từ khoá>&c=apps&hl=<ngôn ngữ>&gl=<nước>`, với
`id/ID`, `ar/EG`, `ar/SA`, `es-419/MX`, `es/ES`. Xem các app học tiếng Anh trẻ em đứng đầu và trả lời:

| Mã | Câu hỏi còn mở |
|---|---|
| id | "Hapus Iklan", "Pulihkan Pembelian" có phải cách nói quen thuộc? Phụ huynh tìm "phonics" hay "belajar membaca"? |
| ar | "إنجليزي للأطفال" (đang dùng ở tên app) hay "تعليم الإنجليزية للأطفال" phổ biến hơn? "أصوات الحروف" có được dùng cho phonics? |
| ar | Trang Play có tự xếp đúng chiều khi tên app mở đầu bằng chữ Latin không? |
| es | "Calificar" và "peque" có ổn ở cả Mexico lẫn Tây Ban Nha? "abecedario" hay "alfabeto"? |

Từ khoá đang có trong [keywords-tracker.md](../../marketing/keywords-tracker.md) chỉ lấy từ tên app thấy khi tìm,
chưa có số lượng tìm kiếm.

Chỉ sửa khi có bằng chứng cụ thể. Sửa xong chạy lại `check.py`, rồi gửi câu đã sửa cho một agent soát.

### Kết quả bước 1 và 2 (2026-12-24)

**Bước 1 xong `id`, `ar`, `es`, `vi`** theo style guide của Microsoft; kết quả ở mục "Đã đối chiếu" trong `locales.md`. Người dùng đã
đồng ý tải 4 file PDF. Chuỗi sửa theo guide: `es` có `error_executed`, `error_network`, `error_network_description`; `vi` có
`paywall_error_purchase_failed`, `onboarding_page3_title`. Tiện ích Chrome chặn `github.com` (Mozilla), `support.google.com`,
`dle.rae.es`. ProZ mở được nhưng chỉ bàn về nghề soát bản dịch máy, không có luật cho ngôn ngữ nào. Các ngôn ngữ khác đối chiếu ở các đợt sau; xem `locales.md`.

**Bước 2**, xem trên Play web. Ô gợi ý tìm kiếm là gợi ý của Google, không phải số lượng tìm.

| Mã | Thấy gì | Kết luận |
|---|---|---|
| id | Ô gợi ý có "inggris anak"; gõ "phonics" chỉ ra gợi ý tiếng Anh; gõ "belajar membaca" ra gợi ý và app học đọc nói chung (TK, SD) | giữ tên app |
| id | Chưa thấy app trẻ em nào ghi "Hapus Iklan" hay "Pulihkan Pembelian" trên trang Play | **còn mở** |
| ar | Ô gợi ý (SA) có cả "انجليزي للاطفال" lẫn "تعليم الانجليزية للاطفال"; tên app hay dùng "الإنجليزية للأطفال" hơn | giữ tên app |
| ar | Ô gợi ý có "اصوات الحروف الانجليزيه"; app Geared Kids viết "أصوات الحروف" và "دمج الأصوات", tên app ghi "فونكس" | giữ "أصوات الحروف" |
| ar | "BOOKR Class: إنجليزية للأطفال" và "Buddy.ai: …" hiện đúng chiều trên Play web | ổn trên web, chưa xem app Play trên máy |
| es | Play Mexico ghi "Calificaciones y opiniones", Play Tây Ban Nha ghi "Valoraciones y reseñas" | "Calificar" hợp Mexico, lệch ở Tây Ban Nha; **giữ "Calificar"**, người dùng đồng ý 2026-12-24, vì app chỉ có một `values-es` |
| es | "Mi peque" có trong một đánh giá Lingokids, không rõ người viết ở nước nào; Lingokids tự viết "tu hijo" | chưa đủ bằng chứng để sửa; **còn mở** |
| es | Gợi ý cho "abecedario" là "para niños", "aprender a leer" (MX, ES); cho "alfabeto" là "ruso", "griego" (MX) | giữ "abecedario" |

Đã sửa một chỗ: hai dòng trong listing `id` đổi ngoặc thẳng sang ngoặc cong. `check.py` đạt cả 5 ngôn ngữ.

### Bước 3: dọn dẹp sau khi dịch

Đã dịch đủ 23 ngôn ngữ. Còn: đổi tên hoặc bỏ thư mục listing cũ mang nhãn STALE (`es-MX`, `id-ID`,
`th-TH`; `pt-BR`, `tr-TR`, `ko-KR`, `ja-JP` đã được ghi đè bằng bản mới), đổi mục `es-MX` trong keywords-tracker, thêm locale vào `LOCALES` của `fetch-live.py`, chạy
`make-paste.py` cho các listing mới.

## Đang ở đâu

| Ngôn ngữ | Vòng soát | Nghiêm trọng / lớn / nhỏ ở vòng 1 | Trạng thái |
|---|---|---|---|
| en | 2 | 0 / 5 / 16 | đã sửa, vòng 2 sạch |
| vi | 2 | 0 / 0 / 12 | đã sửa; vòng 2 còn 2 lỗi nhỏ, đã sửa |
| id | 1 | 0 / 0 / 4 | đã sửa |
| ar | 1 | 0 / 0 / 3 | đã sửa |
| es (es-419, es-ES) | 1 | 0 / 0 / 6 | đã sửa; 2 lỗi lặp ở cả hai vùng |
| pt | 1 | 0 / 0 / 5 | đã sửa; hỏi người Brazil về tiêu đề level 4 "CONSOANTES JUNTAS" |
| tr | 1 | 0 / 0 / 6 | đã sửa; hỏi người Thổ về tên app và "YAN YANA ÜNSÜZLER" |
| th | 1 | 0 / 0 / 7 | đã sửa, độ chắc trung bình; hỏi người Thái về "พยัญชนะคู่", "ไม่ใช่จากการท่องตัวสะกด", phụ đề onboarding trang 2 |
| ko | 1 | 0 / 0 / 0 | sạch; hỏi người Hàn về tên app và tiêu đề level 4 |
| ja | 1 | 0 / 0 / 1 | đã sửa; cổng phụ huynh dùng số chữ Hán, trẻ lớp 1 ở Nhật đọc được |
| zh-TW | 1 | 0 / 0 / 3 | sửa 2, bước lọc bỏ 1 |
| it | 1 | 0 / 0 / 5 | sửa 4, bước lọc bỏ 1 |
| de | 1 | 0 / 0 / 2 | đã sửa |
| fr | 1 | 0 / 0 / 1 | đã sửa |
| pl | 1 | 0 / 0 / 6 | đã sửa; tên app dài đúng 30 ký tự nên không có dấu hai chấm |
| ru | 1 | 0 / 0 / 2 | bước lọc giữ câu cũ cả 2 |
| uk | 1 (2 agent) | 0 / 0 / 4 | đã sửa |
| hi | 1 (2 agent) | 0 / 0 / 8 | đã sửa; hỏi người Ấn Độ về tiêu đề level 4, 5 và cách gọi cổng phụ huynh |
| bn | 1 (2 agent) | 0 / 0 / 2 | đã sửa; hỏi người Bangladesh về tiêu đề level 4 và tên app |
| ur | 1 (2 agent) | 0 / 0 / 6 | đã sửa, độ chắc trung bình; hỏi người Pakistan về tiêu đề level 4 và lời chào "السلام علیکم" ở cổng phụ huynh |
| fil | 1 (2 agent) | 0 / 0 / 6 | đã sửa, độ chắc trung bình; tên app đổi thành "ABC Phonics: English Pambata" ngày 2026-12-25 |
| ms | 1 (2 agent) | 0 / 0 / 4 | sửa 3, bước lọc giữ câu cũ 1; hỏi người Malaysia về tên app |
| ro | 1 (2 agent) | 0 / 0 / 3 | đã sửa; hỏi người Romania về "ce sunet face fiecare literă" và tên app |

Các câu sửa sau vòng cuối đã qua `check.py` nhưng **chưa được agent soát lại**.

Đã kiểm trên máy ảo (Android 17, API 37): onboarding, cổng phụ huynh, Settings, màn mua, màn mất mạng, chuỗi giả dài không
tràn. Tiếng hướng dẫn vẫn phát khi chọn tiếng Indonesia. Bài học vẫn là tiếng Anh, trái sang phải khi máy để tiếng
Ả Rập. Không phải màn nào cũng được xem ở cả ba ngôn ngữ. Unit test bản debug đạt.

## File

| File | Là gì |
|---|---|
| `docs/i18n/brief.md`, `keys.json`, `config.json`, `store-source.json` | Đầu vào của skill |
| `docs/i18n/drafts/*.json` | Bản dịch hiện tại (app + store), đầu vào của `check.py` |
| `values-{vi,id,in,ar,es,pt,tr,th,ko,ja,zh-rTW,it,de,fr,pl,ru,uk,ro,hi,bn,ur,fil,ms}/strings.xml` | Chữ đã chép vào app, khớp bản nháp |
| `marketing/store-listing/{en-US,vi-VN,id,ar,es-419,es-ES,pt-BR,tr-TR,th,ko-KR,ja-JP,zh-TW,it-IT,de-DE,fr-FR,pl-PL,ru-RU,uk,ro,hi-IN,bn-BD,ur,fil,ms}/listing.md` | Listing mới |
| `core/ui/.../theme/AppLanguage.kt` | `ParentLocale`, `LocalPromptLanguage`, chọn ngôn ngữ, dấu phẩy, viết hoa |
| `~/.claude/skills/translate-verify/` | Skill, checklist, bài học, `history.csv` (ngoài repo) |

Trang so sánh cho người dùng duyệt: <https://claude.ai/artifact/Xdgg3LcqStiCpKHXPuuvND> (riêng tư).

Lệnh kiểm:

```bash
python3 ~/.claude/skills/translate-verify/scripts/check.py check \
  --config docs/i18n/config.json --draft docs/i18n/drafts --lang en vi id ar es pt tr th ko ja zh-TW it de fr pl ru uk ro hi bn ur fil ms
```

## Bẫy đã gặp

- **Đừng chạy `check.py apply` với `en` hay với file nháp `vi` đầy đủ.** `apply` không ghi được chuỗi `en`, và ghi đè toàn bộ
  `listing.md`, làm mất phần giải thích dài của `vi-VN`. Với `vi`, chỉ apply file có phần `app`; listing thì sửa ba khối chữ bằng tay.
- App đọc ngôn ngữ máy một lần khi khởi động. Thử bằng `adb shell cmd locale set-app-locales
  com.beely.phonicskids.debug --locales ar` thì phải tắt hẳn app rồi mở lại. Thử xong đặt lại `--locales ''`.
- Lựa chọn ngôn ngữ trong Settings thắng ngôn ngữ máy. Muốn thử theo máy thì chọn lại "System default".
- `uiautomator dump` hay lỗi "null root node" vì màn hình có chuyển động, rồi để lại file cũ. Chụp ảnh màn hình chắc hơn.
- Giá chèn vào câu Ả Rập hoặc Urdu phải bọc bằng `isolatedLtr()`, không thì `$4.99` hiện thành `4.99$`. Đã xem Settings và màn mua trên Pixel_9a.
- Mục "OTHER" trong Settings còn tiếng Anh là đúng: chỉ có ở bản debug.

- Cổng phụ huynh tiếng Nhật: người dùng chốt **giữ** số chữ Hán (一, 二, 三) ngày 2026-12-25, dù bé lớp 1 có thể đọc được.
- Màn mua tiếng Ý: dòng ghi chú trên nút mua đã căn giữa (`PaywallFooter.kt`), đã xem trên Pixel_9a ngày 2026-12-25.
- `fr pl ru uk ro hi bn ur fil ms`: đã xem cổng phụ huynh, Settings, màn mua trên Pixel_9a ngày 2026-12-25. Chưa xem onboarding và màn mất mạng.
  Máy ảo này chỉ còn khoảng 550 MB trống, cài bản mới có thể lại báo hết chỗ.

## Điều kiện phát hành

- Hộp chọn hiện 23 ngôn ngữ, cả 23 đã có bản dịch.
- `local.properties` thiếu `ADMOB_ANDROID_APP_ID`, `ADMOB_ANDROID_BANNER_AD_UNIT_ID`,
  `ADMOB_ANDROID_INTERSTITIAL_AD_UNIT_ID`, nên bản release không build được.
- Listing mới, trang web chính sách và điều khoản, mục "Contains ads" và Data safety phải lên **cùng lúc** với bản có
  quảng cáo. Người dùng tự đăng trên Play Console.
- Detekt còn báo lỗi trong code cũ (`feature/learningpath`, `core/ui` iOS, `AppNavHost.kt`).

## Người dùng đã yêu cầu

- Mỗi ngôn ngữ một agent soát riêng, soát xong mới đưa vào app.
- Skill dùng lại được cho app sau, có checklist, ghi lỗi và cải thiện dần.
- Được dùng Chrome để mở trang bị chặn.

Kế hoạch đã duyệt thêm: không commit khi chưa được yêu cầu, không sinh audio hay ảnh mới, chỉ soát bằng model hãng
khác (ví dụ Gemini) khi người dùng yêu cầu. Kế hoạch đầy đủ:
`~/.claude/plans/de-tang-luot-truy-playful-newt-of-d8a04a9b-5755-4b40-b7fc-7063cce68efc.md`.
