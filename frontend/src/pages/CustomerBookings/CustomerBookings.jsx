import { useState, useEffect } from "react";
import styles from "./CustomerBookings.module.css";
import { useAuth } from "../../contexts/AuthContext";
import api from "../../services/callService.js";
import Loading from "../../components/Loading/Loading.jsx";
import BookingSlab from "../../components/BookingSlab/BookingSlab.jsx";
import { useNavigate, useSearchParams } from "react-router";

export default function CustomerBookings({}) {
  const [previousBookings, setPreviousBookings] = useState([]);
  const [upcomingBookings, setUpcomingBookings] = useState([]);
  const [cancelledBookings, setCancelledBookings] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [errMsg, setErrMsg] = useState(null);
  const [currentPage, setCurrentPage] = useState(1);
  const [canPaginate, setCanPaginate] = useState(true);
  const { accessToken } = useAuth();
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();

  const handleBookingsResponse = ({ previous, upcoming, cancelled }) => {
    setPreviousBookings((prev) => [...prev, ...previous]);
    setUpcomingBookings((prev) => [...prev, ...upcoming]);
    setCancelledBookings((prev) => [...prev, ...cancelled]);
  };

  const handleCanPaginate = ({ previous, upcoming, cancelled }) => {
    const maxListLength = Math.max(
      previous.length,
      upcoming.length,
      cancelled.length,
    );
    setCanPaginate(maxListLength == 20);
  };

  const getBookings = async (page) => {
    const response = await api.booking.customerBookings(accessToken, page);

    setIsLoading(false);

    if (!response.ok) {
      setErrMsg(response.error);
      setCanPaginate(false);
      return;
    }

    const { bookings } = response?.data;
    handleBookingsResponse(bookings);
    handleCanPaginate(bookings);
  };

  useEffect(() => {
    getBookings(currentPage);
  }, [currentPage]);

  const tabs = [
    { view: "upcoming", label: "Upcoming", list: upcomingBookings },
    { view: "previous", label: "Previous", list: previousBookings },
    { view: "cancelled", label: "Cancelled", list: cancelledBookings },
  ];

  const activeTab =
    tabs.find((tab) => tab.view === searchParams.get("view")) ?? tabs[0];

  const handleSelectList = (view) => {
    setSearchParams({ view });
  };

  const handleClickBooking = (id) => {
    navigate(`/my-bookings/${id}`);
  };

  return (
    <div className={styles.container}>
      <div className={styles.tabs}>
        {tabs.map((tab, i) => {
          return (
            <button
              className={`${styles.tabs__button} ${activeTab.view === tab.view ? styles["tabs__button--active"] : ""}`}
              key={i}
              onClick={() => handleSelectList(tab.view)}
            >
              {tab.label}
            </button>
          );
        })}
      </div>

      <div className={styles.list__container}>
        <ul className={styles.list}>
          {activeTab.list.map((booking, i) => {
            return (
              <li className={styles.list__item} key={i}>
                <BookingSlab booking={booking} onClick={handleClickBooking} />
              </li>
            );
          })}
        </ul>

        {!isLoading && !errMsg && activeTab.list.length === 0 && (
          <p className={styles.list__empty}>
            There are no {activeTab.view} bookings
          </p>
        )}

        {isLoading && (
          <div className={styles.list__loader}>
            <Loading text="Loading your bookings.." />
          </div>
        )}
      </div>
    </div>
  );
}
