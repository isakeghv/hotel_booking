import { useEffect, useState } from 'react';
import styles from './StaffViewSingleUserBookingPage.module.css';
import { useNavigate, useParams } from 'react-router';
import api from '../../services/callService';
import { useAuth } from '../../contexts/AuthContext';
import LoadingPage from '../LoadingPage/LoadingPage';
import ErrorPage from '../ErrorPage/ErrorPage';

export default function StaffViewSingleUserBookingPage(){
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState(null);
    const {userID, bookingID} = useParams();
    const [booking, setBooking] = useState(null);
    const {accessToken} = useAuth();
    const navigate = useNavigate();

    const handleGetBooking = async() =>{
        const res = await api.staff.getUserSingleBooking(accessToken, bookingID);

        setIsLoading(false);
        if (!res.ok){
            setError(res);
            return
        }

        console.log(res);
        setBooking(res?.data?.booking);
    }

    const handleResetStates = () =>{
        setIsLoading(true);
        setError(false);
    }

    useEffect(() =>{
        handleResetStates();
        handleGetBooking();
    }, [bookingID, userID])

    if (isLoading) return <LoadingPage text="Loading booking" />

    if (error) return <ErrorPage errorResponse={error} />

    return <p>{JSON.stringify(booking)}</p>

}