import styles from "./BackButton.module.css";

export default function BackButton({ page, onClick }) {
  return (
    <button
      type="button"
      className={styles.button}
      aria-label={`Go back to ${page}`}
      title={`Go back to ${page}`}
      onClick={onClick}
    >
      <svg
        className={styles.icon}
        viewBox="0 0 24 24"
        width="24"
        height="24"
        aria-hidden="true"
        focusable="false"
      >
        <path d="M19 12H5M11 6l-6 6 6 6" />
      </svg>
    </button>
  );
}
