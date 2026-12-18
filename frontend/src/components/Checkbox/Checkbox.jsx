import styles from "./Checkbox.module.css";

export default function Checkbox({
  id,
  label,
  checked,
  onChange,
  disabled = false,
  help,
}) {
  const helpId = help ? `${id}-help` : undefined;

  return (
    <div className={styles.checkbox}>
      <input
        id={id}
        name={id}
        type="checkbox"
        checked={checked}
        disabled={disabled}
        aria-describedby={helpId}
        className={styles.checkbox__field}
        onChange={(e) => onChange(e.target.checked)}
      />
      <label htmlFor={id} className={styles.checkbox__label}>
        {label}
      </label>
      {help && (
        <p id={helpId} className={styles.checkbox__help}>
          {help}
        </p>
      )}
    </div>
  );
}
