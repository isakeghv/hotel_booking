import { useEffect, useState } from "react";
import styles from "./LoadingPage.module.css";
import Loading from "../../components/Loading/Loading";

export default function LoadingPage({ text = "Loading" }) {
  const [dots, setDots] = useState("");

  useEffect(() => {
    const interval = setInterval(() => {
      setDots((prev) => (prev.length < 3 ? prev + "." : ""));
    }, 1000);
    return () => clearInterval(interval);
  }, []);

  return (
    <div className={styles.container}>
      <h1 className={styles.container__headline}>
        {text}
        <span className={styles.container__dots} aria-hidden="true">
          {dots}
        </span>
      </h1>
      <Loading />
    </div>
  );
}
