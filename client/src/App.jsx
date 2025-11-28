import { useEffect, useState } from "react";

import { Alert, Container, Navbar } from "react-bootstrap";
import { useLocation, useNavigate } from "react-router-dom";
import axios from "axios";

import AuthedRoutes from "./AuthedRoutes.jsx";
import UnauthedRoutes from "./UnauthedRoutes.jsx";

const App = () => {

	const [token, setToken] = useState("");
	const [user, setUser] = useState({});
	const [errorMessage, setErrorMessage] = useState("");

	// handles unknown errors from api requests
	const errorHandler = (error) => {
		console.dir(error)
		setErrorMessage(error.response.data.message ?? "An unknown error occurred")
		if (error.response.data.errors) {
			return Promise.reject(error.response.data.errors)
		}
	};

	// api url base for requests
	const BASE_URL = "http://localhost:8080";

	const authorisedRequest = (url, method, data = {}) => axios({
		method,
		url: `${BASE_URL}${url}`,
		data,
		headers: {
			"Authorization": `Bearer ${token}`
		}
	}).catch(errorHandler);

	// handles storing login data once api works
	const loginHandler = ({ data }) => {
		setToken(data.token);
		setUser(data.user);
		setErrorMessage("");
		nav("/")
		localStorage.setItem("token", data.token);
		localStorage.setItem("user", JSON.stringify(data.user))
	};

	useEffect(() => {
		setToken(localStorage.getItem("token") ?? "");
		setUser(JSON.parse(localStorage.getItem("user") ?? "{}"));
	}, []);

	// axios based auth handler
	const client = {
		getModules: (id) => authorisedRequest(`/modules/${id}`, "GET"),
		signup: (data) => axios({
			method: "POST",
			url: `${BASE_URL}/auth/signup`,
			data
		}).then(loginHandler).catch(errorHandler),
		login: (data) => axios({
			method: "POST",
			url: `${BASE_URL}/auth/login`,
			auth: data,
		}).then(loginHandler).catch(errorHandler),
	};

	const nav = useNavigate();
	const location = useLocation();

	useEffect(() => {
		setErrorMessage("");
	}, [location.pathname]);

	// Function to log user out
	const logout = () => {
		setToken("");
		setUser({});
		localStorage.removeItem("token");
		localStorage.removeItem("user");
		nav("/");
	};

	return (
		<Container>
			{/* Customised styles go here */}
			<style type="text/css">
				{`	
					.btn-flat {
						background-color: #6E29A9;
						color: white;
					}
					
					.btn-flat:hover {
						outline: 2px solid #6E29A9;
						background-color: white;
						color: #6E29A9;
					}
					
					.navbar-custom {
						position: absolute;
						top: 0; left: 0;
						z-index: 1000;
						background-color: #6E29A9;
						width: 100vw;
						color: white;
						padding-left: 2rem;
						padding-right: 2rem;
					}
					
					.content {
						margin-top: 10vh;
					}
					
					.module-card {
						background-color: #6E29A9;
						border-radius: 25px;
						display: flex;
				`}
			</style>

			{/* Header Bar across all pages */}
			<Navbar variant={"custom"}>Assessment Progress Tracker</Navbar>

			{errorMessage !== "" && (
				<Alert className="content" variant="danger">
					{errorMessage}
				</Alert>
			)}

			{/* Checks whether to use authenticated routes or not */}
			{token === ""
				? <UnauthedRoutes client={client}/>
				: <AuthedRoutes user={user} client={client} logout={logout}/>
			}
		</Container>
	);
};

export default App;
