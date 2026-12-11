import styles from "./Home.module.css";
import Header from "../../components/Header/Header";
import Button from "../../components/Button/Button";
import Layout from "../../Layout/Layout";
import Form from "../../components/Form/Form";
import { useState } from "react";
import Input from "../../components/Input/Input";
import Loading from "../../components/Loading/Loading";
import LoadingPage from "../LoadingPage/LoadingPage";

export default function Home({}) {
  const [email, setEmail] = useState("");
  const [pwd, setPwd] = useState("");
  const [emailErr, setEmailErr] = useState(null);
  const [pwdErr, setPwdErr] = useState(null);

  const handleSubmit = () => {
    console.log(email, pwd)
  };
  return (
    <p>Temp homepage</p>
  );
}
