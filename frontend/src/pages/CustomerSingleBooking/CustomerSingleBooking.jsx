import { useEffect, useState } from "react";
import styles from "./CustomerSingleBooking.module.css";
import Alert from "../../components/Alert/Alert";
import StatusChip from "../../components/StatusChip/StatusChip";
import { useParams } from "react-router";
import { useAuth } from "../../contexts/AuthContext";
import api from "../../services/callService";
import Loading from "../../components/Loading/Loading";
import BackButton from "../../components/BackButton/BackButton";
import Button from "../../components/Button/Button";
import BookingItemSlab from "../../components/BookingItemSlab/BookingItemSlab";
import PopUpWindow from "../../components/PopUpWindow/PopUpWindow";
import { useNavigate, useLocation } from "react-router";
import LoadingPage from "../LoadingPage/LoadingPage";
import ErrorPage from "../ErrorPage/ErrorPage";

export default function CustomerSingleBooking({}) {
  const { bookingID } = useParams();
  const { accessToken } = useAuth();
  const [booking, setBooking] = useState();
  const [isLoading, setIsLoading] = useState(true);
  const [err, setErr] = useState(null);
  const [canCancel, setCanCancel] = useState(false);
  const [showCancelPopUp, setShowCancelPopUp] = useState(false);
  const [loadingText, setLoadingText] = useState("Loading booking");
  const navigate = useNavigate();
  const location = useLocation();

  const fetchBooking = async () => {
    const res = await api.booking.singleCustomerBooking(accessToken, bookingID);

    setIsLoading(false);

    if (!res.ok) {
        setErr(res);
      return;
    }

    const booking = res.data.booking;
    setBooking(booking);
    setCanCancel(!booking.cancelled && isBeforeStartDay(booking.from));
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

  useEffect(() => {
    setErr(null);
    setIsLoading(true);
    fetchBooking();
  }, [bookingID]);

  const formattedDate = (booking) => {
    const from = new Date(booking.from);
    const to = new Date(booking.from);
    to.setDate(to.getDate() + booking.nights);

    const fromDay = from.toLocaleDateString(undefined, { dateStyle: "medium" });
    const toDay = to.toLocaleDateString(undefined, { dateStyle: "medium" });

    return `${fromDay} - ${toDay}`;
  };

  const handleClickItem = (itemId) => {
    navigate(`/my-bookings/${bookingID}/items/${itemId}`);
  };

  const handleGoBack = () => {
    if (location.key !== "default") navigate(-1);
    else navigate(`/my-bookings/${bookingID}`);
  };

  const handleCancelBooking = async () => {
    setShowCancelPopUp(false);
    setLoadingText("Cancelling booking");
    setIsLoading(true);

    const res = await api.booking.cancelBooking(accessToken, bookingID);

    if (!res.ok) {
      setIsLoading(false);
      setErr(res);
      return;
    }

    setLoadingText("Loading updated booking");
    await fetchBooking();
  };

  if (isLoading) {
    return <LoadingPage text={loadingText} />;
  }

  if (err){
    return <ErrorPage errorResponse={err}/>
  }

  return (
    <article className={styles.container} aria-labelledby="booking-title">
      <BackButton page="my bookings" onClick={() => navigate("/my-bookings")} />

      {booking && (
        <>
          <section className={styles.summary} aria-labelledby="booking-title">
            <header className={styles.summary__header}>
              <h1 id="booking-title" className={styles.summary__title}>
                Booking
              </h1>
              {booking.cancelled && (
                <StatusChip status="danger" text="Cancelled" />
              )}
            </header>

            <dl className={styles.summary__details}>
              <div className={styles.summary__detail}>
                <dt>Date</dt>
                <dd>{formattedDate(booking)}</dd>
              </div>
              <div className={styles.summary__detail}>
                <dt>Nights</dt>
                <dd>{booking.nights}</dd>
              </div>
              <div className={styles.summary__detail}>
                <dt>Rooms</dt>
                <dd>{booking.items?.length ?? 0}</dd>
              </div>
              <div className={styles.summary__detail}>
                <dt>Total</dt>
                <dd>
                  {booking.total} {booking.currency}
                </dd>
              </div>
            </dl>

            {canCancel && (
              <div className={styles.summary__actions}>
                <Button
                  danger
                  type="button"
                  text="Cancel booking"
                  aria="Cancel booking"
                  onClick={() => setShowCancelPopUp(true)}
                />
              </div>
            )}
          </section>

          {canCancel && showCancelPopUp && (
            <PopUpWindow
              onExit={() => setShowCancelPopUp(false)}
              labelledBy="cancel-title"
              describedBy="cancel-text"
            >
              <h2 id="cancel-title" className={styles.cancel__title}>
                Cancel booking?
              </h2>
              <p id="cancel-text" className={styles.cancel__text}>
                Are you sure you want to cancel this booking ({formattedDate(booking)})?
                This cannot be undone.
              </p>
              {startsWithin48Hours(booking.from) && (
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
                  text="Keep booking"
                  aria="Keep booking"
                  onClick={() => setShowCancelPopUp(false)}
                />
                <Button
                  danger
                  type="button"
                  text="Cancel booking"
                  aria="Confirm cancelling the booking"
                  onClick={handleCancelBooking}
                />
              </div>
            </PopUpWindow>
          )}

          <section className={styles.items} aria-labelledby="items-title">
            <h2 id="items-title" className={styles.items__title}>
              Rooms
            </h2>
            <ol className={styles.items__list}>
              {booking.items?.map((item, i) => {
                return (
                  <li key={item.itemId ?? i} className={styles.items__item}>
                    <BookingItemSlab
                      item={item}
                      position={i + 1}
                      currency={booking.currency}
                      onClick={handleClickItem}
                    />
                  </li>
                );
              })}
            </ol>
          </section>
        </>
      )}
    </article>
  );
}
