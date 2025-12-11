import { useRef, useState } from "react";

import { Alert, Button, Form } from "react-bootstrap";
import { Link, useNavigate } from "react-router-dom";

// Code for login form component - will display error on submit until api works
const LoginForm = ({ client }) => {
	/**
	 * This contains the code for the login form. 
	 * 
	 * @param {Function} nav - navigation function from react router dom.
	 * @param {const} passwordRef - this is the reference for the user password. 
	 * @param {Function} submitHandker - Handles form submission and user login. 
	 * 
	 */
	const nav = useNavigate();

	const usernameRef = useRef(null);
	const passwordRef = useRef(null);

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
			<h1>Login</h1>
			<p>
				Don't have an account yet? Click <Link to={"/signup"}>here</Link> to
				signup
			</p>
			{hasError && (
				<Alert variant="danger">
					Login failed. Please check your username and password and try again.
					(under dev, may be api error)
				</Alert>
			)}
			<Form.Group controlId="username">
				<Form.Label column={true}>Username</Form.Label>
				<Form.Control
					ref={usernameRef}
					type="text"
					placeholder="Enter your username"
				/>
			</Form.Group>
			<Form.Group controlId="password" aria-autocomplete={"inline"}>
				<Form.Label column={true}>Password</Form.Label>
				<Form.Control
					ref={passwordRef}
					type="password"
					placeholder="Enter your password"
				/>
			</Form.Group>
			<Button variant="flat" type="submit" style={{marginTop: "2vh"}}>
				Submit
			</Button>
		</Form>
	);
};

export default LoginForm;
