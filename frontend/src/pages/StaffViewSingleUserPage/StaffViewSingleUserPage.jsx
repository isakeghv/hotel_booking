import { useNavigate, useParams } from "react-router";
import api from "../../services/callService";
import styles from "./StaffViewSingleUserPage.module.css";
import { useAuth } from "../../contexts/AuthContext";
import { useEffect, useState } from "react";
import ErrorPage from "../ErrorPage/ErrorPage";
import LoadingPage from "../LoadingPage/LoadingPage";
import Button from "../../components/Button/Button";
import StatusChip from "../../components/StatusChip/StatusChip";

export default function StaffViewSingleUserPage() {
  const { userID } = useParams();
  const { accessToken, permissionLevel } = useAuth();
  const [error, setError] = useState(null);
  const [user, setUser] = useState(null);
  const [bookings, setBookings] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [page, setPage] = useState(1);
  const [hasMoreBookings, setHasMoreBookings] = useState(true);
  const navigate = useNavigate()

  const handleGetUserBookings = async () => {
    const res = await api.staff.getUserBookings(accessToken, userID, page);

    setIsLoading(false);
    if (!res.ok) {
      setError(res);
      return;
    }

    const newBookings = res?.data?.bookings ?? [];
    setUser(res.data?.user);
    setHasMoreBookings(newBookings.length >= 20);
    setBookings((prev) => [...(prev ?? []), ...newBookings]);
  };

  useEffect(() => {
    handleGetUserBookings(page);
  }, [userID, page]);

  const handleNavigateBooking = (bookingID) =>{
    navigate(`/staff/users/${userID}/bookings/${bookingID}`);
  }

  if (error) {
    return <ErrorPage errorResponse={error} />;
  }

  if (isLoading) {
    return <LoadingPage text="Loading user" />;
  }

  const formatDate = (date) =>
    new Date(date).toLocaleDateString(undefined, { dateStyle: "medium" });

  const userName =
    user?.firstName || user?.lastName
      ? `${user?.firstName ?? ""} ${user?.lastName ?? ""}`.trim()
      : "Unknown user";

  const accountStatus =
    user?.isActive === null || user?.isActive === undefined
      ? { status: "neutral", text: "Account status unknown" }
      : user.isActive
        ? { status: "success", text: "Account active" }
        : { status: "danger", text: "Account inactive" };

  return (
    <div className={styles.container}>
      <div className={styles.container__top}>
        <h1 className={styles.container__headline}>{userName}</h1>
        <StatusChip status={accountStatus.status} text={accountStatus.text} />
      </div>

      <section className={styles.bookings} aria-labelledby="bookings-title">
        <h2 id="bookings-title" className={styles.bookings__headline}>
          Bookings
        </h2>

        {bookings?.length > 0 ? (
          <ul className={styles.bookings__list}>
            {bookings.map((booking) => {
              const stay = `${formatDate(booking.from)} – ${formatDate(booking.to)}`;

              return (
                <li className={styles.booking} key={booking.bookingId}>
                  <h3 className={styles.booking__dates}>{stay}</h3>
                  <dl className={styles.booking__facts}>
                    <div className={styles.booking__fact}>
                      <dt>Nights</dt>
                      <dd>{booking.nights}</dd>
                    </div>
                    <div className={styles.booking__fact}>
                      <dt>Rooms</dt>
                      <dd>{booking.rooms}</dd>
                    </div>
                  </dl>
                  {booking.cancelled && (
                    <StatusChip status="danger" text="Cancelled" />
                  )}
                  <button
                    type="button"
                    className={styles.booking__button}
                    aria-label={`Open the booking for ${stay}`}
                    title="Open booking"
                    onClick={() => handleNavigateBooking(booking.bookingId)}
                  ></button>
                </li>
              );
            })}
          </ul>
        ) : (
          <p className={styles.bookings__empty}>This user has no bookings.</p>
        )}

        <div className={styles.bookings__actions}>
          <Button
            secondary
            type="button"
            text="View more"
            aria="View more bookings"
            title="View more bookings"
            disabled={!hasMoreBookings}
            onClick={() => setPage(page + 1)}
          />
        </div>
      </section>
    </div>
  );
}
