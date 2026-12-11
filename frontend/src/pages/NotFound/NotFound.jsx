import styles from './NotFound.module.css';

export default function NotFound({text = "Could not find the requested resource"}){
    return(
        <div className={styles.container}>
            <h1 className={styles.container__headline}>
                Not found...
            </h1>
            <p className={styles.container__paragraph}>
                {text}
            </p>
        </div>
    )
}