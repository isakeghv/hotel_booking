import styles from './Form.module.css';

export default function Form({children, onSubmit}){

    const handleOnSubmit = e =>{
        e.preventDefault()
        onSubmit()
    }

    return (
        <form onSubmit={handleOnSubmit} className={styles.form}>
            {children}
        </form>
    )
}