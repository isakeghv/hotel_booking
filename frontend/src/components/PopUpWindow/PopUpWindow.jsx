import { useEffect, useRef } from "react";
import IconButton from "../IconButton/IconButton";
import styles from "./PopUpWindow.module.css";

export default function PopUpWindow({
  children,
  onExit,
  labelledBy,
  describedBy,
  size = "s",
}) {
  const dialogRef = useRef(null);

  useEffect(() => {
    const dialog = dialogRef.current;
    const opener = document.activeElement;

    if (dialog && !dialog.open) dialog.showModal();

    return () => {
      if (dialog?.open) dialog.close();
      if (opener instanceof HTMLElement && opener.isConnected) opener.focus();
    };
  }, []);

  const handleCancel = (e) => {
    e.preventDefault();
    onExit();
  };

  const handleClick = (e) => {
    if (e.target === dialogRef.current) onExit();
  };

  return (
    <dialog
      ref={dialogRef}
      className={`${styles.popup} ${styles[`popup--${size}`]}`}
      aria-labelledby={labelledBy}
      aria-describedby={describedBy}
      onCancel={handleCancel}
      onClick={handleClick}
    >
      <div className={styles.popup__content}>{children}</div>
      <div className={styles.popup__close}>
        <IconButton secondary label="Close" onClick={onExit}>
          <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
            <path d="M6 6l12 12M18 6L6 18" />
          </svg>
        </IconButton>
      </div>
    </dialog>
  );
}
