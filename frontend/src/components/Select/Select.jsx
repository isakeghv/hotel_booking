import styles from "./Select.module.css";

export default function Select({
  id,
  label,
  value,
  onChange,
  placeholder,
  disabled = false,
  required = true,
  markOptional = true,
  help,
  width = "l",
  children,
}) {
  const helpId = help ? `${id}-help` : undefined;

  return (
    <div className={`${styles.select} ${styles[`select--${width}`]}`}>
      <label htmlFor={id} className={styles.select__label}>
        {label}
        {!required && markOptional && (
          <span className={styles.select__optional}> (optional)</span>
        )}
      </label>
      {help && (
        <p id={helpId} className={styles.select__help}>
          {help}
        </p>
      )}
      <select
        id={id}
        name={id}
        value={value}
        disabled={disabled}
        required={required}
        aria-describedby={helpId}
        className={styles.select__field}
        onChange={(e) => onChange(e.target.value)}
      >
        {placeholder && <option value="">{placeholder}</option>}
        {children}
      </select>
    </div>
  );
}
