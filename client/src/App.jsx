import { useEffect, useState } from "react";

import { Alert, Container, Navbar, Button, Image } from "react-bootstrap";
import { Link, useLocation, useNavigate } from "react-router-dom";
import axios from "axios";
import "bootstrap/dist/css/bootstrap.min.css";

import AuthedRoutes from "./AuthedRoutes.jsx";
import UnauthedRoutes from "./UnauthedRoutes.jsx";
import { ModuleContext } from "./contexts/ModuleContext.jsx";
import { UserContext } from "./contexts/UserContext.jsx";

const App = () => {
	const [token, setToken] = useState("");
	const [user, setUser] = useState({});
	const [errorMessage, setErrorMessage] = useState("");
	const [modules, setModules] = useState(
		// dummy modules for testing before api is functional
		[
			[
				"CS101",
				"Introduction to Computer Science",
				"Dr. Smith",
				"Prof. Johnson",
				["AS123", "AS456", "AS789"],
			],
			["MA202", "Advanced Mathematics", "Dr. Brown", "Dr. Davis", ["AS234", "AS567"]],
			["PH303", "Physics III", "Dr. Wilson", "Prof. Taylor", ["AS345", "AS678"]],
			["EN404", "English Literature", "Dr. Moore", "Prof. Anderson", ["AS456", "AS789"]],
		]
	);

	// handles unknown errors from api requests
	const errorHandler = (error) => {
		console.dir(error);
		setErrorMessage(error.response.data.message ?? "An unknown error occurred");
		if (error.response.data.errors) {
			return Promise.reject(error.response.data.errors);
		}
	};

	// api url base for requests
	const BASE_URL = "http://localhost:8080";

	const authorisedRequest = (url, method, data = {}) =>
		axios({
			method,
			url: `${BASE_URL}${url}`,
			data,
			headers: {
				Authorization: `Bearer ${token}`,
			},
		}).catch(errorHandler);

	// handles storing login data once api works
	const loginHandler = ({ data }) => {
		setToken(data.token);
		setUser(data.user);
		setErrorMessage("");
		if (user.modules) {
			setModules(data.user.modules);
		}
		nav("/");
		localStorage.setItem("token", data.token);
		localStorage.setItem("user", JSON.stringify(data.user));
	};

	useEffect(() => {
		setToken(localStorage.getItem("token") ?? "");
		setUser(JSON.parse(localStorage.getItem("user") ?? "{}"));
	}, []);

	// axios based auth handler
	const client = {
		getModules: (id) => authorisedRequest(`/modules/${id}`, "GET"),
		signup: (data) =>
			axios({
				method: "POST",
				url: `${BASE_URL}/auth/signup`,
				data,
			})
				.then(loginHandler)
				.catch(errorHandler),
		login: (data) =>
			axios({
				method: "POST",
				url: `${BASE_URL}/auth/login`,
				auth: data,
			})
				.then(loginHandler)
				.catch(errorHandler),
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

	const addModule = () => {
		nav("/logout");
	};

	return (
		<Container>
			{/* Customised styles go here */}
			<style type='text/css'>
				{`
					h1, h2, h3, h4, h5, h6 {
						font-family: "Source Serif", Georgia, serif; !important
					}
					
					p, label, a, span, div {
						font-family: "Source Sans", Helvetica, Arial, sans-serif; !important;
					}

					body {
					    height: 120vh;
					}
					
					.container {
						font-family: font-family: "Merriweather Sans", Avenir, Helvetica, Arial, sans-serif; !important;
					}	
				
					.btn-flat {
						background-color: #6E29A9;
						color: white;
						max-width: fit-content;
						outline: none;
					}
					
					.btn-flat:hover {
						outline: 2px solid #6E29A9;
						background-color: white;
						color: #6E29A9;
					}
					
					.btn:first-child:active {
						outline: solid 4px #6E29A9;
						background-color: #e9dcfb;
						color: #6E29A9;
					}
					
					.navbar-custom {
						position: absolute;
						top: 0; left: 0;
						z-index: 1000;
						
						background-color: #6E29A9;
						color: white;
						
						width: 100vw;
						height: 8vh;
						
						padding-right: 2rem;
					}
					
					.content {
						margin-top: 10vh;
						background-color: #e9dcfb;
						padding: 2rem;
						border-radius: 25px;
					}
					
					.card {
						background-color: white;
						padding: 1rem;
						margin-bottom: 5vh;
						border-radius: 25px;
						border: 2px solid #6E29A9;
					}
					
					.ins {
						background-color: white;
						margin-bottom: 1rem;
						border-radius: 15px;
						border: 2px solid #6E29A9;
					}
				`}
			</style>

			{/* Header Bar across all pages */}
			<Navbar variant={"custom"}>
				<Link to={"https://sheffield.ac.uk"} target={"_blank"}>
					<Image
						src={"/imgs/uni-logo-white.png"}
						alt={"University Logo"}
						height={50}
						style={{ marginLeft: "5vw", marginRight: "10vw" }}
					/>
				</Link>

				<Link to={"/"} style={{ textDecoration: "none", color: "white" }}>
					<h2 style={{ marginBottom: "0", marginTop: "0" }}>Assessment Progress Tracker</h2>
				</Link>
				{/*{user && user.role === "module-lead" && (*/}
				<Button
					variant={"flat"}
					style={{ marginLeft: "auto" }}
					onClick={addModule}
					disabled={token === ""}
				>
					Add Module
				</Button>
				{/*)}
				{user && (*/}
				<Button
					variant={"flat"}
					style={{ marginLeft: "5vw" }}
					onClick={logout}
					disabled={token === ""}
				>
					Logout
				</Button>
				{/*)}*/}
			</Navbar>

			{errorMessage !== "" && (
				<Alert className='content' variant='danger'>
					{errorMessage}
				</Alert>
			)}
			<UserContext value={user}>
				<ModuleContext value={modules}>
					{/* Checks whether to use authenticated routes or not */}
					{token === "" ? (
						<UnauthedRoutes client={client} module={null} />
					) : (
						<AuthedRoutes user={user} client={client} logout={logout} />
					)}
				</ModuleContext>
			</UserContext>
		</Container>
	);
};

export default App;
