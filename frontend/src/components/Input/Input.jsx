import StatusIcon from "../StatusIcon/StatusIcon";
import styles from "./Input.module.css";

export default function Input({
  type = "text",
  placeholder,
  value,
  label,
  id,
  onChange,
  onBlur,
  disabled = false,
  required = true,
  minLength,
  maxLength,
  minValue = null,
  maxValue = null,
  help,
  errMsg,
  width = "l",
  inputMode,
  autoComplete,
  accept,
  describedBy,
  children,
}) {
  const isFile = type === "file";

  const helpId = help ? `${id}-help` : undefined;
  const errId = errMsg ? `${id}-error` : undefined;
  const ariaDescribedBy =
    [describedBy, helpId, errId].filter(Boolean).join(" ") || undefined;

  return (
    <div
      className={`${styles.input} ${styles[`input--${width}`]} ${disabled ? styles["input--disabled"] : ""}`}
    >
      <span className={styles.input__heading}>
        <label htmlFor={id} className={styles.input__label}>
          {label}{required && "*"}
          {!required && (
            <span className={styles.input__optional}> (optional)</span>
          )}
        </label>
        {children}
      </span>
      {help && (
        <p id={helpId} className={styles.input__help}>
          {help}
        </p>
      )}
      <input
        id={id}
        name={id}
        type={type}
        value={isFile ? undefined : value}
        accept={accept}
        placeholder={placeholder}
        disabled={disabled}
        required={required}
        minLength={minLength}
        maxLength={maxLength}
        min={minValue ?? undefined}
        max={maxValue ?? undefined}
        inputMode={inputMode}
        autoComplete={autoComplete}
        aria-invalid={Boolean(errMsg)}
        aria-describedby={ariaDescribedBy}
        className={`${styles.input__field} ${errMsg ? styles["input__field--error"] : ""}`}
        onChange={(e) => onChange(isFile ? e.target.files[0] : e.target.value)}
        onBlur={onBlur}
      />
      {errMsg && (
        <p id={errId} className={styles.input__error}>
          <StatusIcon status="danger" className={styles.input__icon} />
          {errMsg}
        </p>
      )}
    </div>
  );
}
