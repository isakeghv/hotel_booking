import styles from './Form.module.css';

export default function Form({children, onSubmit, isLoading = false, noValidate = false}){

    const handleOnSubmit = e =>{
        e.preventDefault()
        onSubmit()
    }

    return (
        <form
            onSubmit={handleOnSubmit}
            className={styles.form}
            aria-busy={isLoading}
            noValidate={noValidate}
        >
            {children}
        </form>
    )
}
