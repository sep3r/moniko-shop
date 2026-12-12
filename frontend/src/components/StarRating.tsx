import { useState } from 'react';

interface DisplayProps {
  /** 0 تا 5 (اعشاری مجاز) */
  value: number;
  size?: number;
  label?: string;
}

/** نمایش ستاره‌ها (فقط‌خواندنی) با پر شدن اعشاری. */
export function Stars({ value, size = 16, label }: DisplayProps) {
  const pct = Math.max(0, Math.min(5, value)) / 5 * 100;
  return (
    <span className="stars" style={{ fontSize: size }} role="img" aria-label={label ?? `امتیاز ${value} از ۵`}>
      <span className="stars-bg" aria-hidden="true">★★★★★</span>
      <span className="stars-fg" aria-hidden="true" style={{ width: `${pct}%` }}>★★★★★</span>
    </span>
  );
}

interface InputProps {
  value: number;
  onChange: (v: number) => void;
}

/** انتخاب امتیاز ۱ تا ۵ با ماوس، لمس و کیبورد. */
export function StarInput({ value, onChange }: InputProps) {
  const [hover, setHover] = useState(0);
  const shown = hover || value;
  const labels = ['', 'خیلی بد', 'بد', 'متوسط', 'خوب', 'عالی'];
  return (
    <div className="star-input" role="radiogroup" aria-label="امتیاز شما">
      {[1, 2, 3, 4, 5].map((n) => (
        <button
          key={n}
          type="button"
          role="radio"
          aria-checked={value === n}
          aria-label={`${n} از ۵`}
          className={n <= shown ? 'on' : ''}
          onMouseEnter={() => setHover(n)}
          onMouseLeave={() => setHover(0)}
          onFocus={() => setHover(n)}
          onBlur={() => setHover(0)}
          onClick={() => onChange(n)}
        >
          ★
        </button>
      ))}
      <span className="star-input-label">{labels[shown] || 'امتیاز را انتخاب کنید'}</span>
    </div>
  );
}
