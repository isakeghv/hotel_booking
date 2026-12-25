import { useEffect, useState } from "react";
import { useAuth } from "../../contexts/AuthContext";
import styles from "./StaffViewUsersPage.module.css";
import api from "../../services/callService";
import LoadingPage from "../LoadingPage/LoadingPage";
import ErrorPage from "../ErrorPage/ErrorPage";
import Form from "../../components/Form/Form";
import Input from "../../components/Input/Input";
import Select from "../../components/Select/Select";
import { roleOptionsFor, roleValues } from "./roleOptions";
import Button from "../../components/Button/Button";
import Alert from "../../components/Alert/Alert";
import { useNavigate, useSearchParams } from "react-router";
import Loading from "../../components/Loading/Loading";
import StatusChip from "../../components/StatusChip/StatusChip";

export default function StaffViewUsersPage() {
  const { accessToken, permissionLevel } = useAuth();
  const [isLoading, setIsLoading] = useState(true);
  const [users, setUsers] = useState([]);
  const [displayedUsers, setDisplayedUsers] = useState(null);
  const [showLoading, setShowLoading] = useState(false);
  const [page, setPage] = useState(1);
  const [roleFilter, setRoleFilter] = useState(null);
  const [hasMoreUsers, setHasMoreUsers] = useState(true);
  const [error, setError] = useState(false);
  const [searchParams, setSearchParams] = useSearchParams();
  const [filterErr, setFilterErr] = useState(null);
  const navigate = useNavigate();

  const createSearchFilter = () => {
    const fields = {
      firstName: searchParams.get("firstName") || "",
      lastName: searchParams.get("lastName") || "",
      phoneNumber: searchParams.get("phoneNumber") || "",
      email: searchParams.get("email") || "",
      role: searchParams.get("role") || "",
    };

    const notNull = (field) =>
      field != "" && field != null && field != undefined;

    const hasContent =
      notNull(fields.firstName) ||
      notNull(fields.lastName) ||
      notNull(fields.phoneNumber) ||
      notNull(fields.role) ||
      notNull(fields.email);

    return { hasContent, fields };
  };

  const [filter, setFilter] = useState(createSearchFilter()?.fields);

  const handleGetUsers = async () => {
    if (!isLoading) setShowLoading(true);
    const res = await api.staff.getUserList(accessToken, page);

    setIsLoading(false);
    setShowLoading(false);
    if (!res.ok) {
      setError(res);
      return;
    }
    setHasMoreUsers(res.data.length >= 20);
    const nextUsers = [...users, ...res.data];
    setUsers(nextUsers);
    setDisplayedUsers(applyRoleFilter(nextUsers, roleFilter));
  };

  const applyRoleFilter = (list, role) =>
    role === null ? list : list.filter((user) => user?.role === role);

  const handleChangeRoleFilter = (value) => {
    const role = value === "" ? null : value;
    setRoleFilter(role);
    setDisplayedUsers(applyRoleFilter(users, role));
  };

  const handleSubmitFilter = async () => {
    const filledFields = Object.entries(filter)
      .map(([field, value]) => [field, value.trim()])
      .filter(([, value]) => value !== "");

    if (filledFields.length === 0) {
      setFilterErr("Fill in at least one of the fields to search.");
      return;
    }

    setSearchParams(Object.fromEntries(filledFields));
  };

  const handleUpdateFilterState = (value, field) => {
    setFilterErr(null);
    setFilter((prev) => ({
      ...prev,
      [field]: value,
    }));
  };

  const handleSearchWithQuery = async () => {
    const searchFilter = createSearchFilter();
    setFilter(searchFilter.fields);
    if (!searchFilter.hasContent) return;

    setIsLoading(true);
    const filledFields = Object.entries(searchFilter.fields)
      .filter(([, value]) => value !== "")
      .map(([field, value]) =>
        field === "role" ? [field, roleValues[value]] : [field, value],
      )
      .filter(([, value]) => value !== undefined);
    const query = new URLSearchParams(filledFields).toString();
    const res = await api.staff.getUsersByQuery(accessToken, query);

    setIsLoading(false);
    if (!res.ok) {
      setError(res);
      return;
    }

    setUsers(res.data);
    setDisplayedUsers(applyRoleFilter(res.data, roleFilter));
  };

  useEffect(() => {
    if (!createSearchFilter().hasContent) handleGetUsers();
  }, [page, searchParams]);

  useEffect(() => {
    handleSearchWithQuery();
  }, [searchParams]);

  const handleNavigateUser = (userID) => {
    console.log(userID);
    //navigate(`/staff/users/${userID}`)
  };

  const toCapital = (name) => {
    const letters = name.split("");
    letters[0] = letters[0].toUpperCase();
    return letters.join("");
  };

  if (isLoading) return <LoadingPage text="Loading users" />;
  if (error) return <ErrorPage errorResponse={error} />;

  return (
    <div className={styles.container}>
      <h1 className={styles.container__headline}>Users</h1>
      <Form onSubmit={handleSubmitFilter}>
        {filterErr && <Alert status="danger">{filterErr}</Alert>}
        <div className={styles.filter}>
          <Input
            id="filter-first-name"
            label="First name"
            required={false}
            autoComplete="off"
            value={filter.firstName}
            onChange={(val) => handleUpdateFilterState(val, "firstName")}
          />
          <Input
            id="filter-last-name"
            label="Last name"
            required={false}
            autoComplete="off"
            value={filter.lastName}
            onChange={(val) => handleUpdateFilterState(val, "lastName")}
          />
          <Input
            id="filter-email"
            type="email"
            label="Email"
            required={false}
            autoComplete="off"
            value={filter.email}
            onChange={(val) => handleUpdateFilterState(val, "email")}
          />
          <Input
            id="filter-phone"
            type="tel"
            label="Phone number"
            inputMode="tel"
            required={false}
            autoComplete="off"
            value={filter.phoneNumber}
            onChange={(val) => handleUpdateFilterState(val, "phoneNumber")}
          />
          {permissionLevel >= 2 && (
            <Select
              id="filter-role"
              label="Role"
              placeholder="None"
              required={false}
              markOptional={false}
              value={filter.role}
              onChange={(val) => handleUpdateFilterState(val, "role")}
            >
              {roleOptionsFor(permissionLevel).map((role) => (
                <option key={role} value={role}>
                  {role}
                </option>
              ))}
            </Select>
          )}
        </div>
        <Button text="Search" />
      </Form>

      <section className={styles.section}>
        <div className={styles.section__top}>
          <h2 className={styles.section__headline}>Results</h2>
          {permissionLevel >= 2 && (
            <div className={styles.section__filter}>
              <Select
                id="role-filter"
                label="Show role"
                placeholder="None"
                required={false}
                markOptional={false}
                value={roleFilter ?? ""}
                onChange={handleChangeRoleFilter}
              >
                {roleOptionsFor(permissionLevel).map((role) => (
                  <option key={role} value={role}>
                    {role}
                  </option>
                ))}
              </Select>
            </div>
          )}
        </div>
        <ul className={styles.section__list}>
          {displayedUsers.map((user, i) => (
            <li className={styles.section__item} key={user?.userId ?? i}>
              <div className={styles.section__row}>
                <p className={styles.section__name}>
                  {toCapital(user?.firstName)} {toCapital(user?.lastName)}
                </p>
                <p className={styles.section__role}>{user?.role}</p>
              </div>
              <StatusChip
                status={user?.isActive ? "success" : "danger"}
                text={user?.isActive ? "Account active" : "Account inactive"}
              />
              <button
                className={styles.section__button}
                aria-label={`See details for ${toCapital(user?.firstName)} ${toCapital(user?.lastName)}`}
                title={`See details for ${toCapital(user?.firstName)} ${toCapital(user?.lastName)}`}
                onClick={() => handleNavigateUser(user?.userId)}
              ></button>
            </li>
          ))}
        </ul>
        {showLoading && <Loading />}
      </section>
      <Button
        text="See more"
        aria="See more users"
        title="See more users"
        disabled={!hasMoreUsers}
        onClick={() => setPage(page + 1)}
      />
    </div>
  );
}
