import styles from "./Home.module.css";
import Header from "../../components/Header/Header";
import Button from "../../components/Button/Button";
import Layout from "../../Layout/Layout";
import Form from "../../components/Form/Form";
import { useState } from "react";
import Input from "../../components/Input/Input";
import Loading from "../../components/Loading/Loading";
import LoadingPage from "../LoadingPage/LoadingPage";
import api from "../../services/callService";
import { useNavigate } from "react-router";

export default function Home({}) {
  const [email, setEmail] = useState("");
  const [pwd, setPwd] = useState("");
  const [emailErr, setEmailErr] = useState(null);
  const [pwdErr, setPwdErr] = useState(null);

  const [guests, setGuests] = useState(2);
  const [rooms, setRooms] = useState(1);

  const [maxRoomsAmount, setMaxRoomsAmount] = useState(2);

  const pad = (n) => String(n).padStart(2, "0");
  const format = (d) =>
    `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;

  const date = (() => {
    const now = new Date();
    const tomorrowDate = new Date(now);
    tomorrowDate.setDate(now.getDate() + 1);

    return { today: format(now), tomorrow: format(tomorrowDate) };
  })();

  const [fromDate, setFromDate] = useState(date.today);
  const [toDate, setToDate] = useState(date.tomorrow);
  const [minToDate, setMinToDate] = useState(date.tomorrow);

  const navigate = useNavigate();

  const handleSubmit = () => {
    console.log(fromDate, toDate, rooms, guests);
    navigate(
      `/search?rooms=${rooms}&guests=${guests}&from=${fromDate}&to=${toDate}`,
    );
  };

  const handleFromDate = (newDate) => {
    const [y, m, d] = newDate.split("-").map(Number);
    const nextDay = format(new Date(y, m - 1, d + 1));

    setFromDate(newDate);
    setMinToDate(nextDay);

    if (toDate <= newDate) setToDate(nextDay);
  };

  const handleGuestsChange = (newAmount) => {
    setGuests(newAmount);

    if (rooms > newAmount) setRooms(newAmount);
    setMaxRoomsAmount(newAmount);
  };
  return (
    <div className={styles.container}>
      <Form onSubmit={handleSubmit}>
        <Input
          type="date"
          onChange={handleFromDate}
          value={fromDate}
          aria="From which date"
          label="From"
          required
          id="input_date_from"
          minValue={date.today}
        />
        <Input
          type="date"
          onChange={(newDate) => setToDate(newDate)}
          value={toDate}
          aria="To which date"
          label="To"
          required
          id="input_date_to"
          minValue={minToDate}
        />

        <Input
          type="number"
          onChange={handleGuestsChange}
          value={guests}
          aria="Number of guests"
          label="Guests"
          required
          id="input_guests_amount"
          minValue={1}
        />

        <Input
          type="number"
          onChange={(amount) => setRooms(amount)}
          value={rooms}
          aria="Number of rooms"
          label="Rooms"
          required
          id="input_rooms_amount"
          minValue={1}
          maxValue={maxRoomsAmount}
        />

        <Button text="Search availability" />
      </Form>
    </div>
  );
}
