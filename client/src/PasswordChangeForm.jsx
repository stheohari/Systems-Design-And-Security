import { useRef, useState } from "react";

import { Alert, Button, Form } from "react-bootstrap";
import { Link, useNavigate } from "react-router-dom";

// Code for login form component - will display error on submit until api works
const PasswordChangeForm = ({ client }) => {
    /**
     * This contains the code for the login form.
     *
     * @param {Function} nav - navigation function from react router dom.
     * @param {const} passwordRef - this is the reference for the user password.
     * @param {Function} submitHandker - Handles form submission and user login.
     *
     */
    const nav = useNavigate();

    const oldPasswordRef = useRef(null);
    const newPasswordRef = useRef(null);

    const [hasError, setHasError] = useState(false);

    const submitHandler = (e) => {
        e.preventDefault();

        const username = usernameRef.current.value;
        const password = passwordRef.current.value;

        client
            .login({ username, password })
            .then(() => nav("/"))
            .catch(() => setHasError(true));
    };

    return (
        <Form className="content" onSubmit={submitHandler}>
            <h1>Change Password</h1>
            {hasError && (
                <Alert variant="danger">
                    Password change failed. Please check your username and password and try again.
                </Alert>
            )}
            <Form.Group controlId="username">
                <Form.Label column={true} aria-autocomplete={"inline"}>Old Password</Form.Label>
                <Form.Control
                    className={"ins"}
                    ref={oldPasswordRef}
                    type="text"
                    placeholder="Enter your old password"
                />
            </Form.Group>
            <Form.Group controlId="password" aria-autocomplete={"inline"}>
                <Form.Label column={true}>New Password</Form.Label>
                <Form.Control
                    className={"ins"}
                    ref={newPasswordRef}
                    type="password"
                    placeholder="Enter your new password"
                />
            </Form.Group>
            <Button variant="flat" type="submit" style={{marginTop: "2vh"}}>
                Submit
            </Button>
        </Form>
    );
};

export default PasswordChangeForm;
