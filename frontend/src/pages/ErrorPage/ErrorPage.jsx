import { useState } from "react";
import styles from "./ErrorPage.module.css";

export default function ErrorPage({ errorResponse }) {
  const parseErrorResponse = (err) => {
    return {
      message: err.errors ? err.errors : err.error,
      format: err.errors ? "list" : "string",
      type: err.type,
    };
  };

  const err = parseErrorResponse(errorResponse);
  const isList = err.format == "list";

  return (
    <section className={styles.err}>
        <div className={styles.err__container}>
            <h1 className={styles.err__headline}>An error occured...</h1>
            <p className={styles.err__paragraph}>Error-type: {err.type}</p>
        </div>
      {isList && (
        <dl className={styles.err__list}>
          {err.message.map((msg, i) => {
            return (
              <>
                <dt className={styles.err__term}>The issue occured in field "{msg?.field}"</dt>
                <dd className={styles.err_detail}>{msg?.message}</dd>
              </>
            );
          })}
        </dl>
      )}
      {
        !isList && <p className={styles.err__paragraph}>{err.message}</p>
      }
    </section>
  );
}
