import styles from "./SignIn.module.css";
import Header from "../../components/Header/Header";
import Button from "../../components/Button/Button";
import Layout from "../../Layout/Layout";
import Form from "../../components/Form/Form";
import { useState } from "react";
import Input from "../../components/Input/Input";
import api from "../../services/callService.js";
import { useAuth } from "../../contexts/AuthContext.jsx";
import Loading from "../../components/Loading/Loading.jsx";

export default function SignIn({}) {
  const [email, setEmail] = useState("");
  const [pwd, setPwd] = useState("");
  const [emailErr, setEmailErr] = useState(null);
  const [pwdErr, setPwdErr] = useState(null);
  const { setAccessToken } = useAuth();
  const [isLoading, setIsLoading] = useState(false);
  const [errMsg, setErrMsg] = useState(null);

  const handleErrorMessage = (response) => {
    if (response.type == "Validation") {
      response?.errors?.forEach((err) => {
        if (err?.field.toLowerCase() == "email") {
          setEmailErr(err?.message);
        } else setPwdErr(err?.message);
      });
    } else setErrMsg(response?.error);
  };

  const handleResetErr = () => {
    setEmailErr(null);
    setPwdErr(null);
    setErrMsg(null);
  };

  const handleSubmit = async () => {
    handleResetErr();
    setIsLoading(true);
    const response = await api.account.signIn({ email, password: pwd });

    if (!response.ok) {
      handleErrorMessage(response);
      return;
    }

    const accessToken = response.data.accessToken;
    setAccessToken(accessToken);

    setIsLoading(false);
  };
  return (
    <div className={styles.form__container}>
      <Form onSubmit={handleSubmit} isLoading={isLoading}>
        {!isLoading && (
          <>
            <div className={styles.form__section}>
              <h1 className={styles.form__title}>Sign in</h1>
              <Input
                onChange={(e) => setEmail(e)}
                maxLength={50}
                id="email_input"
                label="Email"
                value={email}
                type="email"
                errMsg={emailErr}
              />
            </div>
            <div className={styles.form__section}>
              <Input
                minLength={8}
                maxLength={100}
                onChange={(e) => setPwd(e)}
                id="pwd_input"
                label="Password"
                value={pwd}
                type="password"
                errMsg={pwdErr}
              />
            </div>

            {errMsg && <p className={styles.form__error}>{errMsg}</p>}

            <Button>Sign in</Button>
          </>
        )}
        {isLoading && <Loading text="Trying to sign in" />}
      </Form>
    </div>
  );
}
