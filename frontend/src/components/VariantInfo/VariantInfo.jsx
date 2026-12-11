import { useId } from "react";
import styles from "./VariantInfo.module.css";

export default function VariantInfo({ variant, children }) {
  const headingId = useId();

  return (
    <section className={styles.variant} aria-labelledby={headingId}>
      <header className={styles.variant__header}>
        <p className={styles.variant__label}>Variant</p>
        <h2 id={headingId} className={styles.variant__name}>
          {variant?.name}
        </h2>
      </header>

      {children && (
        <>
          <h3 className={styles.variant__subtitle}>Includes</h3>
          <ul className={styles.variant__list}>{children}</ul>
        </>
      )}
    </section>
  );
}
