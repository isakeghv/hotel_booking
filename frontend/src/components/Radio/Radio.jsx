import styles from "./Radio.module.css";

export default function Radio({ id, name, label, value, checked, onChange }) {
  return (
    <div className={styles.radio}>
      <input
        id={id}
        type="radio"
        name={name}
        value={value}
        checked={checked}
        className={styles.radio__field}
        onChange={() => onChange(value)}
      />
      <label htmlFor={id} className={styles.radio__label}>
        {label}
      </label>
    </div>
  );
}
