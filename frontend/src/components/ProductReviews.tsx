import { FormEvent, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { reviewApi } from '../services/api';
import { ReviewItem, ReviewPage, ReviewStatus } from '../types';
import { useAuth } from '../context/AuthContext';
import { Stars, StarInput } from './StarRating';

const toFa = (n: number) => new Intl.NumberFormat('fa-IR').format(n);
const fmtAvg = (n: number) => new Intl.NumberFormat('fa-IR', { minimumFractionDigits: 1, maximumFractionDigits: 1 }).format(n);
const fmtDate = (iso: string) => new Date(iso).toLocaleDateString('fa-IR');

const statusText: Record<ReviewStatus, string> = {
  PENDING: 'در انتظار تایید مدیر',
  APPROVED: 'تایید شده و نمایش داده می‌شود',
  REJECTED: 'تایید نشد',
};

interface Props {
  productId: number;
  data: ReviewPage | null;
  /** بعد از ثبت/حذف نظر، داده‌ی صفحه‌ی اول از سرور دوباره گرفته شود */
  onChanged: () => void;
}

export default function ProductReviews({ productId, data, onChanged }: Props) {
  const { user } = useAuth();
  const [items, setItems] = useState<ReviewItem[]>([]);
  const [page, setPage] = useState(0);
  const [loadingMore, setLoadingMore] = useState(false);

  const [rating, setRating] = useState(0);
  const [title, setTitle] = useState('');
  const [body, setBody] = useState('');
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [editing, setEditing] = useState(false);

  // با هر بار دریافت صفحه‌ی اول، لیست را از نو بساز
  useEffect(() => {
    setItems(data?.items ?? []);
    setPage(data?.page ?? 0);
  }, [data]);

  const mine = data?.mine ?? null;
  const summary = data?.summary;
  const hasMore = !!data && page + 1 < data.totalPages;

  const startEdit = () => {
    if (mine) {
      setRating(mine.rating);
      setTitle(mine.title ?? '');
      setBody(mine.body);
    }
    setEditing(true);
    setNotice('');
    setError('');
  };

  const loadMore = async () => {
    setLoadingMore(true);
    try {
      const res = await reviewApi.list(productId, page + 1);
      setItems((prev) => [...prev, ...res.data.items]);
      setPage(res.data.page);
    } catch {
      setError('دریافت نظرات بیشتر با خطا مواجه شد');
    } finally {
      setLoadingMore(false);
    }
  };

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setError('');
    setNotice('');
    if (rating < 1) {
      setError('لطفاً امتیاز خود را (۱ تا ۵ ستاره) انتخاب کنید');
      return;
    }
    if (body.trim().length < 10) {
      setError('متن نظر باید حداقل ۱۰ کاراکتر باشد');
      return;
    }
    setSaving(true);
    try {
      await reviewApi.save(productId, { rating, title: title.trim() || undefined, body: body.trim() });
      setNotice('نظر شما ثبت شد و بعد از تایید مدیر در سایت نمایش داده می‌شود.');
      setEditing(false);
      onChanged();
    } catch (err: any) {
      setError(err?.response?.data?.message || 'ثبت نظر با خطا مواجه شد. دوباره تلاش کنید.');
    } finally {
      setSaving(false);
    }
  };

  const removeMine = async () => {
    if (!window.confirm('نظر شما حذف شود؟')) return;
    try {
      await reviewApi.deleteMine(productId);
      setNotice('');
      setEditing(false);
      setRating(0);
      setTitle('');
      setBody('');
      onChanged();
    } catch {
      setError('حذف نظر با خطا مواجه شد');
    }
  };

  const showForm = !!user && (!mine || editing);

  return (
    <div className="reviews">
      {summary && summary.count > 0 ? (
        <div className="reviews-summary">
          <div className="reviews-avg">
            <div className="reviews-avg-num">{fmtAvg(summary.average)}</div>
            <Stars value={summary.average} size={20} />
            <div className="reviews-avg-count">از {toFa(summary.count)} نظر</div>
          </div>
          <div className="reviews-bars">
            {[5, 4, 3, 2, 1].map((n) => {
              const c = summary.distribution[String(n)] ?? 0;
              const pct = summary.count ? (c / summary.count) * 100 : 0;
              return (
                <div className="reviews-bar-row" key={n}>
                  <span className="reviews-bar-label">{toFa(n)} ★</span>
                  <span className="reviews-bar"><span style={{ width: `${pct}%` }} /></span>
                  <span className="reviews-bar-count">{toFa(c)}</span>
                </div>
              );
            })}
          </div>
        </div>
      ) : (
        <p className="reviews-empty">هنوز نظری برای این محصول ثبت نشده است. اولین نفر باشید!</p>
      )}

      {/* فرم ثبت نظر */}
      <div className="reviews-form-box">
        {!user && (
          <p>
            برای ثبت نظر ابتدا <Link to="/login" className="link-strong">وارد شوید</Link> یا{' '}
            <Link to="/register" className="link-strong">ثبت‌نام کنید</Link>.
          </p>
        )}

        {user && mine && !editing && (
          <div className="reviews-mine">
            <div className="reviews-mine-head">
              <b>نظر شما</b>
              <span className={`reviews-badge status-${mine.status.toLowerCase()}`}>{statusText[mine.status]}</span>
            </div>
            <Stars value={mine.rating} />
            {mine.title && <div className="review-title">{mine.title}</div>}
            <p className="review-body">{mine.body}</p>
            <button type="button" className="link-btn" onClick={startEdit}>ویرایش</button>
            <button type="button" className="link-btn danger" onClick={removeMine}>حذف</button>
            <div className="reviews-hint">بعد از ویرایش، نظر دوباره باید تایید شود.</div>
          </div>
        )}

        {showForm && (
          <form onSubmit={submit} className="reviews-form">
            <h4>{mine ? 'ویرایش نظر شما' : 'نظر خود را بنویسید'}</h4>
            <div className="form-group">
              <label>امتیاز شما</label>
              <StarInput value={rating} onChange={setRating} />
            </div>
            <div className="form-group">
              <label htmlFor="rv-title">عنوان (اختیاری)</label>
              <input id="rv-title" value={title} maxLength={120} onChange={(e) => setTitle(e.target.value)} />
            </div>
            <div className="form-group">
              <label htmlFor="rv-body">متن نظر</label>
              <textarea id="rv-body" rows={4} value={body} maxLength={2000} onChange={(e) => setBody(e.target.value)}
                placeholder="تجربه‌ی خود را از استفاده از این محصول بنویسید (حداقل ۱۰ کاراکتر)" />
            </div>
            {error && <div className="error-msg">{error}</div>}
            <button type="submit" className="btn btn-primary reviews-submit" disabled={saving}>
              {saving ? 'در حال ثبت...' : 'ثبت نظر'}
            </button>
            {editing && <button type="button" className="link-btn" onClick={() => setEditing(false)}>انصراف</button>}
          </form>
        )}

        {!showForm && error && <div className="error-msg">{error}</div>}
        {notice && <div className="success-msg">{notice}</div>}
      </div>

      {/* لیست نظرات */}
      {items.length > 0 && (
        <ul className="reviews-list">
          {items.map((r) => (
            <li key={r.id} className="review">
              <div className="review-head">
                <Stars value={r.rating} />
                <b className="review-author">{r.authorName}</b>
                {r.verifiedPurchase && <span className="reviews-badge">خریدار این محصول</span>}
                <span className="review-date">{fmtDate(r.createdAt)}</span>
              </div>
              {r.title && <div className="review-title">{r.title}</div>}
              <p className="review-body">{r.body}</p>
            </li>
          ))}
        </ul>
      )}
      {hasMore && (
        <button type="button" className="btn reviews-more" onClick={loadMore} disabled={loadingMore}>
          {loadingMore ? 'در حال بارگذاری...' : 'نمایش نظرات بیشتر'}
        </button>
      )}
    </div>
  );
}
