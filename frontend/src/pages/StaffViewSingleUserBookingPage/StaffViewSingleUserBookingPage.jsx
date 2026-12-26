import { useEffect, useState } from 'react';
import styles from './StaffViewSingleUserBookingPage.module.css';
import { useNavigate, useParams } from 'react-router';
import api from '../../services/callService';
import { useAuth } from '../../contexts/AuthContext';
import LoadingPage from '../LoadingPage/LoadingPage';
import ErrorPage from '../ErrorPage/ErrorPage';
import BackButton from '../../components/BackButton/BackButton';
import StatusChip from '../../components/StatusChip/StatusChip';
import Button from '../../components/Button/Button';
import Alert from '../../components/Alert/Alert';
import PopUpWindow from '../../components/PopUpWindow/PopUpWindow';
import ExtraItem from '../../components/ExtraItem/ExtraItem';
import {
    formatDateTime,
    formatNights,
    formatPrice,
    formatStay,
    fullName,
    hasOwnStay,
    hasStarted,
    itemStatus,
    startsWithin48Hours,
} from './bookingHelpers';
import CancelledBy from '../../components/CancelledBy/CancelledBy';

export default function StaffViewSingleUserBookingPage(){
    const [isLoading, setIsLoading] = useState(true);
    const [loadingText, setLoadingText] = useState("Loading booking");
    const [error, setError] = useState(null);
    const {userID, bookingID} = useParams();
    const [booking, setBooking] = useState(null);
    const [showCancelPopUp, setShowCancelPopUp] = useState(false);
    const [showCancelSuccess, setShowCancelSuccess] = useState(false);
    const {accessToken} = useAuth();
    const navigate = useNavigate();

    const handleGetBooking = async() =>{
        const res = await api.staff.getUserSingleBooking(accessToken, bookingID, userID);

        setIsLoading(false);
        if (!res.ok){
            setError(res);
            return
        }

        setBooking(res?.data?.booking);
    }

    const handleResetStates = () =>{
        setIsLoading(true);
        setLoadingText("Loading booking");
        setError(false);
        setShowCancelSuccess(false);
    }

    const handleCancelBooking = async (ignoreRefundDeadline) =>{
        setShowCancelPopUp(false);
        setLoadingText("Cancelling booking");
        setIsLoading(true);
        const res = await api.staff.cancelSingleUsersBooking(accessToken, bookingID, userID, ignoreRefundDeadline);

        if (!res.ok){
            setIsLoading(false);
            setError(res);
            return;
        }

        setShowCancelSuccess(true);
        setLoadingText("Loading updated booking");
        await handleGetBooking();
    }

    const handleNavigateItem = itemID =>{
        // TODO: Implement actual navigation at a later stage
        console.log(itemID);
    }

    const handleNAvigateRoomType = roomTypeID =>{
        // TODO: Implement actual navigation at a later stage
        console.log(roomTypeID);
    }

    const handleNavigateVariant = variantID =>{
        // TODO: Implement actual navigation at a later stage
        console.log(variantID);
    }

    const handleNavigateExtra = extraID =>{
        // TODO: Implement actual navigation at a later stage
        console.log(`/staff/extras?item=${extraID}`)
    }

    useEffect(() =>{
        handleResetStates();
        handleGetBooking();
    }, [bookingID, userID])

    if (isLoading) return <LoadingPage text={loadingText} />

    if (error) return <ErrorPage errorResponse={error} />

    const userName = fullName(booking?.user);
    const stay = formatStay(booking?.from, booking?.to);
    const canCancel = !booking?.cancelled && !hasStarted(booking?.from);
    const refundChoice = startsWithin48Hours(booking?.from);

    const cancelledAt = (entity) =>
        entity?.cancelledAt ? formatDateTime(entity.cancelledAt) : null;

    return (
        <div className={styles.container}>
            <BackButton
                page={userName}
                onClick={() => navigate(`/staff/users/${userID}`)}
            />

            <div className={styles.container__top}>
                <h1 className={styles.container__headline}>Booking for {userName}</h1>
                <div className={styles.container__state}>
                    <p className={styles.container__status}>
                        Status:{" "}
                        <StatusChip
                            status={booking?.cancelled ? "danger" : "success"}
                            text={booking?.cancelled ? "Cancelled" : "Active"}
                        />
                    </p>
                    {booking?.cancelled && <CancelledBy by={booking?.cancelledBy} at={cancelledAt(booking)} />}
                </div>
            </div>

            {showCancelSuccess && (
                <Alert status="success">The booking is cancelled.</Alert>
            )}

            <div className={styles.booking}>
                <dl className={styles.booking__facts}>
                    <div className={styles.booking__fact}>
                        <dt className={styles.booking__term}>Stay</dt>
                        <dd className={styles.booking__value}>{stay}</dd>
                    </div>
                    <div className={styles.booking__fact}>
                        <dt className={styles.booking__term}>Nights</dt>
                        <dd className={styles.booking__value}>{booking?.nights}</dd>
                    </div>
                    <div className={styles.booking__fact}>
                        <dt className={styles.booking__term}>Rooms</dt>
                        <dd className={styles.booking__value}>{booking?.items?.length ?? 0}</dd>
                    </div>
                    <div className={styles.booking__fact}>
                        <dt className={styles.booking__term}>Total</dt>
                        <dd className={styles.booking__value}>
                            {formatPrice(booking?.total, booking?.currency)}
                        </dd>
                    </div>
                    <div className={styles.booking__fact}>
                        <dt className={styles.booking__term}>Booked at</dt>
                        <dd className={styles.booking__value}>{formatDateTime(booking?.bookedAt)}</dd>
                    </div>
                </dl>

                {canCancel && (
                    <Button
                        danger
                        type="button"
                        text="Cancel booking"
                        onClick={() => setShowCancelPopUp(true)}
                    />
                )}
            </div>

            {canCancel && showCancelPopUp && (
                <PopUpWindow
                    onExit={() => setShowCancelPopUp(false)}
                    labelledBy="cancel-title"
                    describedBy="cancel-text"
                >
                    <h2 id="cancel-title" className={styles.cancel__title}>
                        Cancel this booking?
                    </h2>
                    <p id="cancel-text" className={styles.cancel__text}>
                        This cancels the booking for {userName} ({stay}). This cannot be undone.
                    </p>
                    {refundChoice && (
                        <Alert status="warning">
                            The stay starts in less than 48 hours. Choose whether {userName} gets a refund.
                        </Alert>
                    )}
                    <div className={styles.cancel__actions}>
                        <Button
                            secondary
                            type="button"
                            text="No"
                            aria="No, keep the booking"
                            onClick={() => setShowCancelPopUp(false)}
                        />
                        {refundChoice ? (
                            <>
                                <Button
                                    danger
                                    type="button"
                                    text="Yes, with refund"
                                    onClick={() => handleCancelBooking(true)}
                                />
                                <Button
                                    danger
                                    type="button"
                                    text="Yes, without refund"
                                    onClick={() => handleCancelBooking(false)}
                                />
                            </>
                        ) : (
                            <Button
                                danger
                                type="button"
                                text="Yes"
                                aria="Yes, cancel the booking"
                                onClick={() => handleCancelBooking(false)}
                            />
                        )}
                    </div>
                </PopUpWindow>
            )}

            <section className={styles.rooms}>
                <h2 className={styles.rooms__headline}>Rooms</h2>
                <ul className={styles.rooms__list}>
                    {booking?.items?.map((item) => {
                        const status = itemStatus(item);
                        const included = [
                            ...(item?.includes ?? []),
                            ...(item?.variant?.includes ?? []),
                        ];

                        return (
                            <li className={styles.rooms__item} key={item?.itemId}>
                                <article className={styles.room}>
                                    {item?.image?.filePath && (
                                        <img
                                            className={styles.room__image}
                                            src={item.image.filePath}
                                            alt={item.image.altText ?? ""}
                                            width="640"
                                            height="360"
                                            loading="lazy"
                                        />
                                    )}

                                    <div className={styles.room__content}>
                                        <header className={styles.room__header}>
                                            <h3 className={styles.room__title}>{item?.roomType}</h3>
                                            <p className={styles.room__number}>Room {item?.roomNumber}</p>
                                            <p className={styles.room__variant}>
                                                Variant: {item?.variant?.variantName}
                                            </p>
                                        </header>

                                        <div className={styles.room__status}>
                                            <StatusChip status={status.status} text={status.text} />
                                            {item?.cancelled && <CancelledBy by={item?.cancelledBy} at={cancelledAt(item)} />}
                                        </div>

                                        <dl className={styles.room__facts}>
                                            {hasOwnStay(item, booking) && (
                                                <>
                                                    <div className={styles.room__fact}>
                                                        <dt className={styles.room__term}>Stay</dt>
                                                        <dd className={styles.room__value}>
                                                            {formatStay(item?.from, item?.to)}
                                                        </dd>
                                                    </div>
                                                    <div className={styles.room__fact}>
                                                        <dt className={styles.room__term}>Nights</dt>
                                                        <dd className={styles.room__value}>{item?.nights}</dd>
                                                    </div>
                                                </>
                                            )}
                                            <div className={styles.room__fact}>
                                                <dt className={styles.room__term}>
                                                    Room, {formatNights(item?.nights)}
                                                </dt>
                                                <dd className={styles.room__value}>
                                                    {formatPrice(item?.price, booking?.currency)}
                                                </dd>
                                            </div>
                                            <div className={styles.room__fact}>
                                                <dt className={styles.room__term}>Total</dt>
                                                <dd className={styles.room__value}>
                                                    {formatPrice(item?.total, booking?.currency)}
                                                </dd>
                                            </div>
                                        </dl>

                                        {(included.length > 0 || item?.extras?.length > 0) && (
                                            <div className={styles.room__groups}>
                                                {included.length > 0 && (
                                                    <div className={styles.group}>
                                                        <h4 className={styles.group__title}>Included</h4>
                                                        <ul className={styles.group__list}>
                                                            {included.map((extra, i) => (
                                                                <ExtraItem
                                                                    key={`${extra?.extraId}-${i}`}
                                                                    extra={extra}
                                                                    showAmount={extra?.showAmount}
                                                                />
                                                            ))}
                                                        </ul>
                                                    </div>
                                                )}

                                                {item?.extras?.length > 0 && (
                                                    <div className={styles.group}>
                                                        <h4 className={styles.group__title}>Added services and items</h4>
                                                        <ul className={styles.group__list}>
                                                            {item.extras.map((extra) => (
                                                                <li
                                                                    className={`${styles.addon} ${extra?.cancelled ? styles["addon--cancelled"] : ""}`}
                                                                    key={extra?.extraId}
                                                                >
                                                                    <span className={styles.addon__name}>
                                                                        {extra?.amount} × {extra?.name}
                                                                    </span>
                                                                    <span className={styles.addon__price}>
                                                                        {formatPrice(extra?.price, booking?.currency)}
                                                                    </span>
                                                                    <Button
                                                                        secondary
                                                                        size="s"
                                                                        type="button"
                                                                        text="View"
                                                                        aria={`View ${extra?.name}`}
                                                                        onClick={() => handleNavigateExtra(extra?.extraId)}
                                                                    />
                                                                    {extra?.cancelled && (
                                                                        <div className={styles.addon__status}>
                                                                            <StatusChip status="danger" text="Cancelled" />
                                                                            <CancelledBy by={extra?.cancelledBy} at={cancelledAt(extra)} />
                                                                        </div>
                                                                    )}
                                                                </li>
                                                            ))}
                                                        </ul>
                                                    </div>
                                                )}
                                            </div>
                                        )}

                                        <div className={styles.room__actions}>
                                            <Button
                                                secondary
                                                size="s"
                                                type="button"
                                                text="View booked room"
                                                aria={`View booked room ${item?.roomNumber}`}
                                                onClick={() => handleNavigateItem(item?.itemId)}
                                            />
                                            <Button
                                                secondary
                                                size="s"
                                                type="button"
                                                text="View room type"
                                                aria={`View room type ${item?.roomType}`}
                                                onClick={() => handleNAvigateRoomType(item?.roomTypeId)}
                                            />
                                            <Button
                                                secondary
                                                size="s"
                                                type="button"
                                                text="View variant"
                                                aria={`View variant ${item?.variant?.variantName}`}
                                                onClick={() => handleNavigateVariant(item?.variant?.variantId)}
                                            />
                                        </div>
                                    </div>
                                </article>
                            </li>
                        );
                    })}
                </ul>
            </section>
        </div>
    );
}
