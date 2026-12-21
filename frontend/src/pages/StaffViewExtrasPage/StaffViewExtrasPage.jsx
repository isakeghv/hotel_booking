import { useEffect, useState } from "react";
import { useAuth } from "../../contexts/AuthContext";
import api from "../../services/callService";
import styles from "./StaffViewExtrasPage.module.css";
import LoadingPage from "../LoadingPage/LoadingPage";
import ErrorPage from "../ErrorPage/ErrorPage";
import InfoTip from "../../components/InfoTip/InfoTip";
import Button from "../../components/Button/Button";
import { useNavigate } from "react-router";

export default function StaffViewExtrasPage() {
  const { accessToken, permissionLevel } = useAuth();
  const [extras, setExtras] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(false);
  const [openCategories, setOpenCategories] = useState([]);
  const navigate = useNavigate();

  const handleGetExtras = async () => {
    const res = await api.inventory.getAddonExtras(accessToken);
    if (!res.ok) {
      setError(res);
      return;
    }

    setExtras(res.data.extras);
    setIsLoading(false);
  };

  const handleToggleCategory = (categoryId) => {
    setOpenCategories((prev) =>
      prev.includes(categoryId)
        ? prev.filter((id) => id !== categoryId)
        : [...prev, categoryId],
    );
  };

  useEffect(() => {
    setIsLoading(true);
    handleGetExtras();
  }, []);

  if (isLoading) {
    return <LoadingPage text="Fetching items and services" />;
  }

  if (error) {
    return <ErrorPage errorResponse={error} />;
  }

  return (
    <div className={styles.container}>
      <div className={styles.container__top}>
        <h1 className={styles.container__headline}>Services and items</h1>
        {permissionLevel > 1 && (
          <Button
            text="Create new service or item"
            onClick={() => navigate("/staff/extras/create")}
          />
        )}
      </div>
      <ul className={styles.list}>
        {extras.map((extra, i) => {
          const isOpen = openCategories.includes(extra.categoryId);
          const sublistId = `category-${extra.categoryId}`;
          const toggleText = `${isOpen ? "Hide" : "Show"} ${extra?.category}`;

          return (
            <li className={styles.list__item} key={i}>
              <div className={styles.list__container}>
                <h2 className={styles.list__headline}>{extra?.category}</h2>
                <button
                  type="button"
                  className={styles.list__button}
                  aria-label={toggleText}
                  title={toggleText}
                  aria-expanded={isOpen}
                  aria-controls={sublistId}
                  onClick={() => handleToggleCategory(extra.categoryId)}
                >
                  <svg
                    className={styles.list__icon}
                    viewBox="0 0 24 24"
                    aria-hidden="true"
                    focusable="false"
                  >
                    <path d="M6 9l6 6 6-6" />
                  </svg>
                </button>
              </div>
              <ul id={sublistId} className={styles.list__sublist} hidden={!isOpen}>
                {extra.extras.map((item, j) => (
                  <li className={styles.list__subitem} key={j}>
                    <h3 className={styles.list__subtitle}>{item.name}</h3>
                    <table className={styles.list__table}>
                      <tr className={styles.list__row}>
                        <td className={styles.list__col}>Price: </td>
                        <td className={styles.list__col}>{item.price}</td>
                      </tr>
                      <tr className={styles.list__row}>
                        <td className={styles.list__col}>
                          Bookable:{" "}
                          <InfoTip
                            label="Toggle info-tip"
                            text="Wether guests can add item to their booking or not"
                          />
                        </td>
                        <td className={styles.list__col}>
                          {item.addonPossible ? "Yes" : "No"}
                        </td>
                      </tr>
                      <tr className={styles.list__row}>
                        <td className={styles.list__col}>
                          Is active:{" "}
                          <InfoTip
                            label="Toggle info-tip"
                            text="If the item/service is available to be used or not"
                          />
                        </td>
                        <td className={styles.list__col}>
                          {item.isActive ? "Yes" : "No"}
                        </td>
                      </tr>
                      <tr className={styles.list__row}>
                        <td className={styles.list__col}>
                          Price for:{" "}
                          <InfoTip
                            label="Toggle info-tip"
                            text="Fixed price means its charged once per stay, not per night"
                          />
                        </td>
                        <td className={styles.list__col}>
                          {item.isPriceFixed ? "Entire stay" : "Each night"}
                        </td>
                      </tr>
                    </table>
                  </li>
                ))}
              </ul>
            </li>
          );
        })}
      </ul>
    </div>
  );
}
