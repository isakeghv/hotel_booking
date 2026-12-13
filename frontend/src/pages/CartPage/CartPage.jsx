import { useEffect, useState } from 'react';
import styles from './CartPage.module.css';
import api from '../../services/callService';
import { useAuth } from '../../contexts/AuthContext';
import ErrorPage from '../ErrorPage/ErrorPage';
import LoadingPage from '../LoadingPage/LoadingPage';


export default function CartPage({}){
    const {accessToken} = useAuth();
    const [cart, setCart] = useState(null);
    const [error, setError] = useState(null);
    const [isLoading, setIsLoading] = useState(true);

    const handleGetCart = async() =>{
        const res = await api.cart.getCart(accessToken);

        if (!res.ok){
            setError(res)
            return
        }
        
        setIsLoading(false);
        setCart(res.data.cart);

    }

    useEffect(() =>{
        setIsLoading(true);
        setError(null);
        handleGetCart();

    }, [])

    if (isLoading) return <LoadingPage text="Loading shopping-cart" />

    if (error) return <ErrorPage errorResponse={error} />

    return (
        <section className={styles.container}>
            {JSON.stringify(cart)}
        </section>
    )

}