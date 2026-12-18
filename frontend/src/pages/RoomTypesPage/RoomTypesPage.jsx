import { useEffect, useState } from "react";
import { useNavigate } from "react-router";
import styles from "./RoomTypesPage.module.css";
import api from "../../services/callService";
import ErrorPage from "../ErrorPage/ErrorPage";
import LoadingPage from "../LoadingPage/LoadingPage";
import { useAuth } from "../../contexts/AuthContext";
import RoomTypeCard from "../../components/RoomTypeCard/RoomTypeCard";

export default function RoomTypesPage({}) {
  const { accessToken, permissionLevel, isFetchingToken } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState(null);
  const [isLoading, setIsLoading] = useState(false);
  const [rooms, setRooms] = useState(null);

  const handleGetRoomTypes = async () => {
    const res = await api.inventory.roomTypes(accessToken, permissionLevel);

    if (!res.ok) {
      setError(res);
      return;
    }

    console.log(res.data.rooms);
    setRooms(res?.data?.rooms);
    setIsLoading(false);
  };

  const handleResetStates = () => {
    setError(null);
    setIsLoading(true);
  };

  const handleClickRoomType = (id) => {
    const path =
      accessToken && permissionLevel > 0
        ? `/staff/room-types/${id}`
        : `/room-types/${id}`;
    navigate(path);
  };

  useEffect(() => {
    handleResetStates();
    if (!isFetchingToken) handleGetRoomTypes();
  }, [isFetchingToken]);

  if (error) {
    return <ErrorPage errorResponse={error} />;
  }
  if (isLoading || isFetchingToken)
    return <LoadingPage text="Loading room-types" />;

  return (
    <section className={styles.page} aria-labelledby="room-types-title">
      <header className={styles.page__header}>
        <h1 id="room-types-title" className={styles.page__title}>
          Our rooms
        </h1>
        <p className={styles.page__intro}>
          View our and to see its photos, beds and amenities.
        </p>
      </header>

      {rooms?.length ? (
        <ul className={styles.list}>
          {rooms.map((room) => (
            <li key={room.roomTypeId} className={styles.list__item}>
              <RoomTypeCard
                roomType={room}
                onClick={handleClickRoomType}
                showIsActive={[1, 2, 3].includes(permissionLevel)}
              />
            </li>
          ))}
        </ul>
      ) : (
        <p className={styles.page__empty}>
          There are no room types to show right now.
        </p>
      )}
    </section>
  );
}
