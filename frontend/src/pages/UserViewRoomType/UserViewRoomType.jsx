import { useEffect, useState } from "react";
import styles from "./UserViewRoomType.module.css";
import { useParams } from "react-router";
import api from "../../services/callService";
import { useAuth } from "../../contexts/AuthContext";
import LoadingPage from "../LoadingPage/LoadingPage";
import ErrorPage from "../ErrorPage/ErrorPage";
import ImageGallery from "../../components/ImageGallery/ImageGallery";
import ExtraItem from "../../components/ExtraItem/ExtraItem";

export default function UserViewRoomType() {
  const { roomTypeID } = useParams();
  const { accessToken } = useAuth();
  const [room, setRoom] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [err, setErr] = useState(null);

  const handleGetRoomInfo = async () => {
    const res = await api.inventory.singleRoomType(roomTypeID, accessToken);

    setIsLoading(false);

    console.log(res);
    if (!res.ok) {
      setErr(res);
      return;
    }

    setRoom(res?.data?.room);
  };

  useEffect(() => {
    setErr(null);
    setIsLoading(true);
    handleGetRoomInfo();
  }, [roomTypeID]);

  if (isLoading) {
    return <LoadingPage text="Fetching room-information" />;
  }

  if (err){
    return <ErrorPage errorResponse={err}/>
  }

  const beds = room?.beds
    ?.map((bed) => `${bed.amount} × ${bed.name}`)
    .join(", ");

  return (
    <article className={styles.container} aria-labelledby="room-title">
      <div className={styles.room}>
        {room?.images?.length > 0 && (
          <div className={styles.room__gallery}>
            <ImageGallery images={room.images} label="room images" />
          </div>
        )}

        <div className={styles.room__info}>
          <header className={styles.heading}>
            <h1 id="room-title" className={styles.heading__title}>
              {room?.name}
            </h1>
            <p className={styles.heading__price}>
              <span className={styles.heading__amount}>{room?.price}</span> per
              night
            </p>
          </header>

          <dl className={styles.facts}>
            <div className={styles.facts__item}>
              <dt>Guests</dt>
              <dd>Up to {room?.capacity}</dd>
            </div>
            {beds && (
              <div className={styles.facts__item}>
                <dt>Beds</dt>
                <dd>{beds}</dd>
              </div>
            )}
          </dl>

          {room?.includes?.length > 0 && (
            <section
              className={styles.includes}
              aria-labelledby="includes-title"
            >
              <h2 id="includes-title" className={styles.includes__title}>
                Includes
              </h2>
              <ul className={styles.includes__list}>
                {room.includes.map((extra) => {
                  return <ExtraItem key={extra.extraId} extra={extra} />;
                })}
              </ul>
            </section>
          )}
        </div>
        <p>TODO : Update endpoint to include information</p>
      </div>
    </article>
  );
}
