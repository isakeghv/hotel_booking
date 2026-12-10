import styles from "./SignIn.module.css";
import Header from "../../components/Header/Header";
import Button from "../../components/Button/Button";
import Layout from "../../Layout/Layout";
import Form from "../../components/Form/Form";
import { useState } from "react";
import Input from "../../components/Input/Input";
import api from "../../services/callService.js";
import { useAuth } from "../../contexts/AuthContext.jsx";

export default function SignIn({}) {
  const [email, setEmail] = useState("");
  const [pwd, setPwd] = useState("");
  const [emailErr, setEmailErr] = useState(null);
  const [pwdErr, setPwdErr] = useState(null);
  const { setAccessToken } = useAuth();

  const handleSubmit = async () => {
    const response = await api.account.signIn({ email, password: pwd });

    console.log(response);
    if (response.ok) {
      const accessToken = response.data.accessToken;
      setAccessToken(accessToken);
    }
  };
  return (
    <div className={styles.form__container}>
      <Form onSubmit={handleSubmit}>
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

        <Button>Sign in</Button>
      </Form>
    </div>
  );
}
