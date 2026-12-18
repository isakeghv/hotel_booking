import { useEffect, useState } from "react";
import styles from "./CustomerBookingItem.module.css";
import StatusChip from "../../components/StatusChip/StatusChip";
import Alert from "../../components/Alert/Alert";
import { Link, useLocation, useNavigate, useParams } from "react-router";
import api from "../../services/callService";
import { useAuth } from "../../contexts/AuthContext";
import BackButton from "../../components/BackButton/BackButton";
import Button from "../../components/Button/Button";
import PopUpWindow from "../../components/PopUpWindow/PopUpWindow";
import ExtraItem from "../../components/ExtraItem/ExtraItem";
import VariantInfo from "../../components/VariantInfo/VariantInfo";
import LoadingPage from "../LoadingPage/LoadingPage";
import ErrorPage from "../ErrorPage/ErrorPage";

export default function CustomerBookingItem({}) {
  const { itemID, bookingID } = useParams();
  const [item, setItem] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const { accessToken } = useAuth();
  const [err, setErr] = useState(null);
  const [loadingText, setLoadingText] = useState("Loading item");
  const [cancelTarget, setCancelTarget] = useState(null);
  const navigate = useNavigate();
  const location = useLocation();

  const handleGetItem = async () => {
    const res = await api.booking.bookingItem(accessToken, bookingID, itemID);

    setIsLoading(false);
    if (!res.ok) {
      setErr(res);
      return;
    }

    setItem(res.data.item);
  };

  useEffect(() => {
    handleGetItem();
  }, [itemID, bookingID]);

  const formattedDateTime = (date) => {
    return new Date(date).toLocaleString(undefined, {
      dateStyle: "medium",
      timeStyle: "short",
    });
  };

  const isBeforeStartDay = (from) => {
    const today = new Date();
    today.setHours(0, 0, 0, 0);

    const startDay = new Date(from);
    startDay.setHours(0, 0, 0, 0);

    return today < startDay;
  };

  const startsWithin48Hours = (from) => {
    const hoursUntilStart = (new Date(from) - new Date()) / (1000 * 60 * 60);
    return hoursUntilStart < 48;
  };

  const handleGoBack = () => {
    if (location.key !== "default") navigate(-1);
    else navigate(`/my-bookings/${bookingID}`);
  };

  const handleCancelResponse = async (res) => {
    if (!res.ok) {
      setIsLoading(false);
      setErr(res);
      return;
    }

    setLoadingText("Loading updated item");
    await handleGetItem();
  };

  const handleCancelItem = async () => {
    setCancelTarget(null);
    setLoadingText("Cancelling room");
    setIsLoading(true);

    const res = await api.booking.cancelItem(accessToken, bookingID, itemID);
    await handleCancelResponse(res);
  };

  const handleCancelExtra = async (extra) => {
    setCancelTarget(null);
    setLoadingText(`Cancelling ${extra.name}`);
    setIsLoading(true);

    const res = await api.booking.cancelExtra(
      accessToken,
      bookingID,
      itemID,
      extra.extraId,
    );
    await handleCancelResponse(res);
  };

  const handleConfirmCancel = () => {
    if (cancelTarget?.type === "item") handleCancelItem();
    if (cancelTarget?.type === "extra") handleCancelExtra(cancelTarget.extra);
  };

  if (isLoading) {
    return <LoadingPage text={loadingText} />;
  }

  if (err) {
    return <ErrorPage errorResponse={err} />;
  }

  const isCancelled = item?.status?.cancelled;
  const canCancel = item && !isCancelled && isBeforeStartDay(item.from);

  return (
    <article className={styles.container} aria-labelledby="item-title">
      <BackButton page="booking" onClick={handleGoBack} />


      {item && (
        <>
          <section className={styles.summary} aria-labelledby="item-title">
            {item.roomType?.image?.filePath && (
              <img
                src={item.roomType.image.filePath}
                alt={item.roomType.image.altText ?? ""}
                className={styles.summary__img}
              />
            )}

            <div className={styles.summary__content}>
              <div className={styles.summary__top}>
                <div className={styles.summary__heading}>
                  <header className={styles.summary__header}>
                    <h1 id="item-title" className={styles.summary__title}>
                      {item.roomType?.name}
                    </h1>
                    {isCancelled && (
                      <StatusChip status="danger" text="Cancelled" />
                    )}
                  </header>

                  <nav
                    className={styles.summary__links}
                    aria-label="Related pages"
                  >
                    <Link
                      to={`/room-types/${item.roomType?.roomTypeId}`}
                      className={styles.summary__link}
                    >
                      View room type
                    </Link>
                    <Link
                      to={`/my-bookings/${item.bookingId}`}
                      className={styles.summary__link}
                    >
                      View booking
                    </Link>
                  </nav>
                </div>

                {canCancel && (
                  <div className={styles.summary__actions}>
                    <Button
                      danger
                      type="button"
                      text="Cancel room"
                      aria="Cancel room"
                      onClick={() => setCancelTarget({ type: "item" })}
                    />
                  </div>
                )}
              </div>

              <dl className={styles.summary__details}>
                <div className={styles.summary__detail}>
                  <dt>Check-in</dt>
                  <dd>{formattedDateTime(item.from)}</dd>
                </div>
                <div className={styles.summary__detail}>
                  <dt>Check-out</dt>
                  <dd>{formattedDateTime(item.to)}</dd>
                </div>
                <div className={styles.summary__detail}>
                  <dt>Nights</dt>
                  <dd>{item.nights}</dd>
                </div>
                <div className={styles.summary__detail}>
                  <dt>Guests</dt>
                  <dd>{item.roomType?.capacity}</dd>
                </div>
                {item.roomType?.beds?.length > 0 && (
                  <div className={styles.summary__detail}>
                    <dt>Beds</dt>
                    <dd>
                      {item.roomType.beds
                        .map((bed) => `${bed.amount} × ${bed.name}`)
                        .join(", ")}
                    </dd>
                  </div>
                )}
              </dl>
            </div>
          </section>

          <div className={styles.details}>
            <section className={styles.section} aria-labelledby="prices-title">
              <h2 id="prices-title" className={styles.section__title}>
                Prices
              </h2>
              <dl className={styles.prices}>
                <div className={styles.prices__row}>
                  <dt>Room</dt>
                  <dd>
                    {item.price?.room} {item.currency}
                  </dd>
                </div>
                <div className={styles.prices__row}>
                  <dt>Extras</dt>
                  <dd>
                    {item.price?.extras} {item.currency}
                  </dd>
                </div>
                <div
                  className={`${styles.prices__row} ${styles["prices__row--total"]}`}
                >
                  <dt>Total</dt>
                  <dd>
                    {item.price?.activeTotal} {item.currency}
                  </dd>
                </div>
              </dl>
            </section>

            {item.roomType?.includes?.length > 0 && (
              <section
                className={styles.section}
                aria-labelledby="includes-title"
              >
                <h2 id="includes-title" className={styles.section__title}>
                  Includes
                </h2>
                <ul className={styles.section__list}>
                  {item.roomType.includes.map((extra) => {
                    return (
                      <ExtraItem
                        key={extra.extraId}
                        extra={extra}
                        showAmount={false}
                      />
                    );
                  })}
                </ul>
              </section>
            )}

            {item.variant && (
              <VariantInfo variant={item.variant}>
                {item.variant.includes?.length > 0 &&
                  item.variant.includes.map((extra) => {
                    return (
                      <ExtraItem
                        key={extra.extraId}
                        extra={extra}
                        showAmount={false}
                      />
                    );
                  })}
              </VariantInfo>
            )}

            {item.extras?.length > 0 && (
              <section
                className={styles.section}
                aria-labelledby="extras-title"
              >
                <h2 id="extras-title" className={styles.section__title}>
                  Extras
                </h2>
                <ul className={styles.section__list}>
                  {item.extras.map((extra) => {
                    return (
                      <ExtraItem
                        key={extra.extraId}
                        extra={extra}
                        currency={item.currency}
                        canCancel={canCancel}
                        onCancel={(extra) =>
                          setCancelTarget({ type: "extra", extra })
                        }
                      />
                    );
                  })}
                </ul>
              </section>
            )}
          </div>

          {cancelTarget && (
            <PopUpWindow
              onExit={() => setCancelTarget(null)}
              labelledBy="cancel-title"
              describedBy="cancel-text"
            >
              <h2 id="cancel-title" className={styles.cancel__title}>
                {cancelTarget.type === "item"
                  ? "Cancel room?"
                  : `Cancel ${cancelTarget.extra.name}?`}
              </h2>
              <p id="cancel-text" className={styles.cancel__text}>
                {cancelTarget.type === "item"
                  ? `Are you sure you want to cancel this room (${formattedDateTime(item.from)})?`
                  : `Are you sure you want to cancel ${cancelTarget.extra.name} from this room?`}{" "}
                This cannot be undone.
              </p>
              {startsWithin48Hours(item.from) && (
                <div className={styles.cancel__warning}>
                  <Alert status="warning">
                    The booking starts in less than 48 hours, so it will not be
                    refunded.
                  </Alert>
                </div>
              )}
              <div className={styles.cancel__actions}>
                <Button
                  type="button"
                  text="Keep"
                  aria="Keep and close"
                  onClick={() => setCancelTarget(null)}
                />
                <Button
                  danger
                  type="button"
                  text="Cancel"
                  aria="Confirm cancelling"
                  onClick={handleConfirmCancel}
                />
              </div>
            </PopUpWindow>
          )}
        </>
      )}
    </article>
  );
}
