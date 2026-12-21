import styles from "./Checkbox.module.css";

export default function Checkbox({
  id,
  label,
  checked,
  onChange,
  disabled = false,
  describedBy,
  children,
}) {
  return (
    <div
      className={`${styles.checkbox} ${disabled ? styles["checkbox--disabled"] : ""}`}
    >
      <input
        id={id}
        name={id}
        type="checkbox"
        checked={checked}
        disabled={disabled}
        aria-describedby={describedBy}
        className={styles.checkbox__field}
        onChange={(e) => onChange(e.target.checked)}
      />
      <span className={styles.checkbox__text}>
        <label htmlFor={id} className={styles.checkbox__label}>
          {label}
        </label>
        {children}
      </span>
    </div>
  );
}
