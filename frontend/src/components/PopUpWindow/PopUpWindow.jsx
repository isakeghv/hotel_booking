import { useEffect, useRef } from "react";
import styles from "./PopUpWindow.module.css";

export default function PopUpWindow({
  children,
  onExit,
  labelledBy,
  describedBy,
  wide = false,
}) {
  const dialogRef = useRef(null);

  useEffect(() => {
    const dialog = dialogRef.current;
    if (dialog && !dialog.open) dialog.showModal();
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
      className={`${styles.popup} ${wide ? styles["popup--wide"] : ""}`}
      aria-labelledby={labelledBy}
      aria-describedby={describedBy}
      onCancel={handleCancel}
      onClick={handleClick}
    >
      <div className={styles.popup__content}>{children}</div>
    </dialog>
  );
}
