import IconButton from "../IconButton/IconButton";
import styles from "./BackButton.module.css";

export default function BackButton({ page, onClick }) {
  return (
    <div className={styles.back}>
      <IconButton secondary label={`Go back to ${page}`} onClick={onClick}>
        <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
          <path d="M19 12H5M11 6l-6 6 6 6" />
        </svg>
      </IconButton>
    </div>
  );
}
