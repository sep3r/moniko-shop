import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { adminApi } from '../../services/api';
import { AdminReview, AdminReviewPage, ReviewStatus } from '../../types';
import { Stars } from '../../components/StarRating';
import Pager from '../../components/Pager';

const toFa = (n: number) => new Intl.NumberFormat('fa-IR').format(n);

const statusLabel: Record<ReviewStatus, string> = {
  PENDING: 'در انتظار تایید',
  APPROVED: 'تایید شده',
  REJECTED: 'رد شده',
};

const filters: { value: string; label: string }[] = [
  { value: 'PENDING', label: 'در انتظار تایید' },
  { value: 'APPROVED', label: 'تایید شده' },
  { value: 'REJECTED', label: 'رد شده' },
  { value: '', label: 'همه' },
];

export default function AdminReviews() {
  const [status, setStatus] = useState('PENDING');
  const [page, setPage] = useState(0);
  const [data, setData] = useState<AdminReviewPage | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = useCallback(() => {
    setLoading(true);
    setError('');
    adminApi.getReviews({ status: status || undefined, page, size: 20 })
      .then((res) => setData(res.data))
      .catch(() => setError('خطا در دریافت نظرات'))
      .finally(() => setLoading(false));
  }, [status, page]);

  useEffect(load, [load]);

  const changeStatus = async (r: AdminReview, next: ReviewStatus) => {
    try {
      await adminApi.setReviewStatus(r.id, next);
      load();
    } catch {
      setError('تغییر وضعیت نظر با خطا مواجه شد');
    }
  };

  const remove = async (r: AdminReview) => {
    if (!window.confirm('این نظر برای همیشه حذف شود؟')) return;
    try {
      await adminApi.deleteReview(r.id);
      load();
    } catch {
      setError('حذف نظر با خطا مواجه شد');
    }
  };

  return (
    <div>
      <h2 className="section-title">
        نظرات کاربران
        {data && data.pendingCount > 0 && <span className="reviews-badge"> {toFa(data.pendingCount)} نظر در انتظار تایید</span>}
      </h2>
      <p className="reviews-hint">
        فقط نظرهای «تایید شده» در صفحه‌ی محصول و داده‌ی ساختاریافته‌ی گوگل (ستاره‌ی نتایج جستجو) نمایش داده می‌شوند.
      </p>

      <div className="reviews-filter">
        {filters.map((f) => (
          <button key={f.value} type="button" className={status === f.value ? 'active' : ''}
            onClick={() => { setStatus(f.value); setPage(0); }}>
            {f.label}
          </button>
        ))}
      </div>

      {error && <div className="error-msg">{error}</div>}
      {loading && <div className="loading">در حال بارگذاری...</div>}

      {!loading && data && data.items.length === 0 && <p>نظری در این وضعیت وجود ندارد.</p>}

      {!loading && data && data.items.length > 0 && (
        <table className="admin-table">
          <thead>
            <tr><th>محصول</th><th>نویسنده</th><th>امتیاز و متن</th><th>تاریخ</th><th>وضعیت</th><th>عملیات</th></tr>
          </thead>
          <tbody>
            {data.items.map((r) => (
              <tr key={r.id}>
                <td><Link to={`/products/${r.productId}`} className="link-strong">{r.productName}</Link></td>
                <td>
                  {r.authorName}
                  <br /><small>{r.authorContact}</small>
                  {r.verifiedPurchase && <><br /><small>خریدار این محصول</small></>}
                </td>
                <td className="review-cell">
                  <Stars value={r.rating} size={14} />
                  {r.title && <div className="review-title">{r.title}</div>}
                  <div className="review-body">{r.body}</div>
                </td>
                <td>{new Date(r.createdAt).toLocaleDateString('fa-IR')}</td>
                <td>{statusLabel[r.status]}</td>
                <td>
                  {r.status !== 'APPROVED' && (
                    <button type="button" className="link-btn" onClick={() => changeStatus(r, 'APPROVED')}>تایید</button>
                  )}
                  {r.status !== 'REJECTED' && (
                    <button type="button" className="link-btn" onClick={() => changeStatus(r, 'REJECTED')}>رد</button>
                  )}
                  <button type="button" className="link-btn danger" onClick={() => remove(r)}>حذف</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      {data && <Pager page={page} totalPages={data.totalPages} onChange={setPage} />}
    </div>
  );
}
