import { useEffect, useState } from 'react';
import styles from './CreateExtraPage.module.css';
import api from '../../services/callService';
import { useAuth } from '../../contexts/AuthContext';
import { defaultExtra } from './fieldDefaults';

export default function CreateExtraPage(){
    const {accessToken} = useAuth();
    const [newExtra, setNewExtra] = useState(defaultExtra);
    const [newCategory, setNewCategory] = useState("");
    const [extras, setExtras] = useState(null);
    const [categories, setCategories] = useState(null);
    const [err, setErr] = useState(null);
    const [isLoading, setIsLoading] = useState(false);
    const [selectedCategory, setSelectedCategory] = useState(null);

    const handleGetCategories = async() => {
        const res = api.inventory.getExtraCategories(accessToken);

        if (!res.ok) {
            setErr(res);
        }

        setCategories(res.data?.categories)
    }

    const handleGetExtras = async() =>{
        const res = api.inventory.getAddonExtras(accessToken);
        handleFinishRequest(res);

        setIsLoading(false);
        if (!res.ok) {
            setErr(res);
        }

        setExtras(res.data?.extras);
    }

    const handleCreateCategory = async() =>{
        setIsLoading(true);
        const res = await api.inventory.createExtraCategory(accessToken, {category: newCategory})

        setIsLoading(false);
        if (!res.ok) {
            setErr(res);
        }

        await handleGetCategories();
    }

    const handleAddExtra = async() =>{
        setIsLoading(true);
        const res = await api.inventory.createExtra(accessToken, newExtra)


        setIsLoading(false);
        if (!res.ok) {
            setErr(res);
        }

        await handleGetExtras();
    }

    const handleResetStates = () =>{
        setIsLoading(true);
        setErr(null);
    }

    useEffect(() =>{
        handleResetStates()
        handleGetCategories()
        handleGetExtras();


    }, [])

    return(
        <p></p>
    )
}