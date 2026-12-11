import { useEffect, useState } from "react";
import styles from "./Input.module.css";

export default function Input({
  type = "text",
  placeholder,
  value,
  label,
  id,
  aria,
  onChange,
  disabled = false,
  required = true,
  minLength,
  maxLength,
  errMsg,
  minValue= null,
  maxValue = null,
}) {
  const [focused, setFocused] = useState(false);
  const [hasTypedValue, setHasTypedValue] = useState(false);
  const [errorMessage, setErrorMessage] = useState(null);

  // Use the value prop when it is passed, otherwise what has been typed into the field
  const hasValue = value != null ? value !== "" : hasTypedValue;
  const moveLabel = focused || hasValue;

  const handleChange = (e) => {
    setHasTypedValue(e.target.value !== "");
    onChange(e.target.value);
  };

  const handleErrorMessage = (value) => {
    if (errMsg || !maxLength) return;
    else if (value.length >= maxLength) {
      setErrorMessage(`Cannot be more than ${maxLength} characters`);
    } else setErrorMessage(null);
  };

  return (
    <div className={styles.input__container}>
      <div className={styles.input__anchor}>
        <label
          htmlFor={id}
          aria-label={aria}
          className={`${styles.input__label} ${moveLabel ? styles["input__label--small"] : ""}`}
        >
          {label}
          {required && "*"}
        </label>
        {(!minValue && !maxValue) && <input
          minLength={minLength}
          maxLength={maxLength}
          disabled={disabled}
          onFocus={() => setFocused(true)}
          onBlur={() => setFocused(false)}
          placeholder={placeholder}
          type={type}
          id={id}
          required={required}
          value={value}
          className={styles.input}
          onChange={(e) => {
            handleChange(e);
            handleErrorMessage(e.target.value);
          }}
        />}
        {(minValue || maxValue) && <input
          min={minValue}
          max={maxValue}
          disabled={disabled}
          onFocus={() => setFocused(true)}
          onBlur={() => setFocused(false)}
          placeholder={placeholder}
          type={type}
          id={id}
          required={required}
          value={value}
          className={styles.input}
          onChange={(e) => {
            handleChange(e);
            handleErrorMessage(e.target.value);
          }}
        />}
        {errorMessage && (
          <label htmlFor={id} aria-label={aria} className={styles.input__err}>
            {errorMessage}
          </label>
        )}
      </div>
    </div>
  );
}
