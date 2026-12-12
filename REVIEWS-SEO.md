# نظرات و امتیاز محصول (رفع هشدار aggregateRating / review در Search Console)

گوگل می‌گفت ۱۹ محصول فیلدهای `aggregateRating` و `review` را ندارند. این فیلدها فقط وقتی معتبرند که
نظر واقعی کاربران وجود داشته باشد، برای همین خودِ سیستم نظر ساخته شد و JSON-LD به آن وصل است.
اگر هیچ نظر تاییدشده‌ای نباشد، این دو فیلد **عمداً** در JSON-LD نمی‌آیند (امتیاز ساختگی خلاف قوانین گوگل است).

## چه چیزی اضافه شد
- دیتابیس: مهاجرت `V5__product_reviews.sql` (جدول `product_reviews`) — با Flyway خودکار اجرا می‌شود.
- کاربر واردشده در تب «نظرات کاربران» صفحه‌ی محصول امتیاز ۱ تا ۵ + متن (حداقل ۱۰ کاراکتر) ثبت می‌کند؛
  هر کاربر برای هر محصول یک نظر دارد و می‌تواند ویرایش یا حذفش کند (بعد از ویرایش دوباره باید تایید شود).
- هر نظر اول «در انتظار تایید» است؛ ادمین از **پنل مدیریت ← نظرات کاربران** تایید/رد/حذف می‌کند.
- فقط نظرهای تاییدشده در سایت و JSON-LD دیده می‌شوند. اگر نویسنده این کالا را در سفارش تایید/ارسال/تحویل‌شده
  خریده باشد، برچسب «خریدار این محصول» می‌گیرد. نام نویسنده کوتاه نمایش داده می‌شود (مثلاً «سپهر م.»).
- JSON-LD محصول (هم در React و هم در HTML مخصوص خزنده‌ها: `/api/seo/products/{id}`) شامل
  `aggregateRating` (میانگین و تعداد همه‌ی نظرات تاییدشده) و `review` (۵ نظر اخیر) می‌شود.
- محدودیت اسپم: حداکثر ۱۵ ثبت/ویرایش نظر در ساعت برای هر IP.

## فایل‌های مهم
- بک‌اند: `entity/ProductReview`, `repository/ProductReviewRepository`, `service/ReviewService`,
  `controller/ReviewController` (`/api/products/{id}/reviews`), `controller/AdminReviewController` (`/api/admin/reviews`),
  `controller/SeoController` (JSON-LD سمت سرور)
- فرانت: `components/ProductReviews.tsx`, `components/StarRating.tsx`, `pages/admin/AdminReviews.tsx`,
  `utils/seo.ts` (`buildRatingLd`)

## بعد از دیپلوی
1. چند نظر واقعی ثبت و در پنل تایید کنید.
2. صفحه‌ی محصول را در https://search.google.com/test/rich-results تست کنید (باید «Product snippets» و «Review snippets» بدون خطا باشد).
3. در Search Console ← Product snippets روی «Validate fix» بزنید. تا وقتی نظر تاییدشده‌ای نباشد، هشدار «Missing field» می‌ماند
   و این طبیعی و غیربحرانی است. گوگل ستاره را هم فقط بعد از خزش دوباره (چند روز تا چند هفته) نشان می‌دهد.
