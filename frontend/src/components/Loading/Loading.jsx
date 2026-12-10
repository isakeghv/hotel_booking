import styles from "./Loading.module.css";

export default function Loading({ text }) {
  return (
    <div className={styles.loading__container}>
      <div
        className={`${styles.loading__block} ${styles["loading__block--1"]}`}
      ></div>
      <div
        className={`${styles.loading__block} ${styles["loading__block--2"]}`}
      ></div>
      <div
        className={`${styles.loading__block} ${styles["loading__block--3"]}`}
      ></div>
      <div
        className={`${styles.loading__block} ${styles["loading__block--2"]}`}
      ></div>
      <div
        className={`${styles.loading__block} ${styles["loading__block--3"]}`}
      ></div>
      <div
        className={`${styles.loading__block} ${styles["loading__block--4"]}`}
      ></div>
      <div
        className={`${styles.loading__block} ${styles["loading__block--3"]}`}
      ></div>
      <div
        className={`${styles.loading__block} ${styles["loading__block--4"]}`}
      ></div>
      <div
        className={`${styles.loading__block} ${styles["loading__block--5"]}`}
      ></div>
      {text && <p className={styles.loading__text}>{text}</p>}
    </div>
  );
}
