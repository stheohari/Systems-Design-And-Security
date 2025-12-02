import { useEffect, useState, useReducer } from "react";

import { Alert, Container, Navbar, Button, Image } from "react-bootstrap";
import { Link, useLocation, useNavigate } from "react-router-dom";
import axios from "axios";
import "bootstrap/dist/css/bootstrap.min.css";

import AuthedRoutes from "./AuthedRoutes.jsx";
import UnauthedRoutes from "./UnauthedRoutes.jsx";
import { ModuleContext, ModuleDispatchContext } from "./contexts/ModuleContext.jsx";
import { UserContext } from "./contexts/UserContext.jsx";

const App = () => {
	const [token, setToken] = useState("");
	const [user, setUser] = useState({});
	const [errorMessage, setErrorMessage] = useState("");

	const initialModules = [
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
	];
	const moduleReducer = (state, action) => {
		switch (action.type) {
			case "SET_MODULES":
				return action.payload;
			case "ADD_MODULE":
				return [...state, action.payload];
			case "UPDATE_MODULE":
				return state.map((mod) => (mod[0] === action.payload[0] ? action.payload : mod));
			case "REMOVE_MODULE":
				return state.filter((mod) => mod[0] !== action.payload);
			default:
				return state;
		}
	};

	const [modules, dispatch] = useReducer(moduleReducer, initialModules);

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
			dispatch({ type: "SET_MODULES", payload: data.user.modules });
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
		addModule: (data) =>
			axios({
				method: "POST",
				url: `${BASE_URL}/module`,
				auth:data,
			})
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

<<<<<<< Updated upstream
=======
	const addModule = () => {
		nav("/add-module");
	};

>>>>>>> Stashed changes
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
				<Link
					className={"btn-flat"}
					style={{ marginLeft: "auto", textDecoration: "none", borderRadius: "12px" }}
					to={"/module/add"}
				>
					<Button variant={"flat"} type={"button"} disabled={token === ""}>
						Add Module
					</Button>
				</Link>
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

			{/* Error message alert box */}
			{errorMessage !== "" && (
				<Alert className='content' variant='danger'>
					{errorMessage}
				</Alert>
			)}

			{/* User Context allows passing user data through stack without needing props */}
			<UserContext value={user}>
				{/* Module Context allows passing modules through stack without needing props */}
				<ModuleContext value={modules}>
					{/* Module Dispatch Context allows passing module edit functions through stack without needing props */}
					<ModuleDispatchContext value={moduleReducer}>
						{/* Checks whether to use authenticated routes or not */}
						{token === "" ? (
							<UnauthedRoutes client={client} module={null} />
						) : (
							<AuthedRoutes user={user} client={client} logout={logout} />
						)}
					</ModuleDispatchContext>
				</ModuleContext>
			</UserContext>
		</Container>
	);
};

export default App;
