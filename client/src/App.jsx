import { useEffect, useState, useReducer } from "react";

import {Alert, Container, Navbar, Button, Image, FormSelect} from "react-bootstrap";
import { Link, useLocation, useNavigate } from "react-router-dom";
import axios from "axios";
import "bootstrap/dist/css/bootstrap.min.css";

import AuthedRoutes from "./routes/AuthedRoutes.jsx";
import UnauthedRoutes from "./routes/UnauthedRoutes.jsx";
import { ModuleContext, ModuleDispatchContext } from "./contexts/ModuleContext.jsx";
import { UserContext, UserDispatchContext } from "./contexts/UserContext.jsx";
import { AssessmentContext, AssessmentDispatchContext } from "./contexts/AssessmentContext.jsx";

const App = () => {
	/**
	 * This component handles routing and authentication
	 * 
	 * @param {string} token - Token for an authenticated user.
	 * @param {string} errorMessage - Message displayed when theres an error.
	 * @param {Array} initialAssessments - Lists of assessments. 
	 * @param {Array} initialModules - List of modules.
	 * @param {Function} assessmentReducer - manages different assessment arrays.
	 * @param {Function} moduleReducer - manages different module arrays.
	 * 
	 */
	const [token, setToken] = useState("");
	const [errorMessage, setErrorMessage] = useState("");


	const dataUser = null;
	const userReducer = (state, action) => {
		switch (action.type) {
			case "SET_USER":
				return action.payload;
			case "UPDATE_USER":
				return { ...state, ...action.payload };
			default:
				return state;
		}
	}

	const initialAssessments = [
		["AS123", "CS101", "Assignment 1", "coursework", "2024-10-01", "completed"],
		["AS456", "CS101", "Midterm Exam", "exam", "2024-11-15", "pending"],
		["AS789", "CS101", "Final Project", "internal", "2024-12-20", "pending"],
		["AS234", "MA202", "Problem Set 1", "coursework", "2024-10-05", "completed"],
		["AS567", "MA202", "Final Exam", "exam", "2024-12-15", "pending"],
		["AS345", "PH303", "Lab Report", "coursework", "2024-10-10", "completed"],
		["AS678", "PH303", "Final Exam", "exam", "2024-12-18", "pending"],
		["AS456", "EN404", "Essay 1", "coursework", "2024-10-12", "completed"],
		["AS789", "EN404", "Final Paper", "coursework", "2024-12-22", "pending"],
	];
	const assessmentReducer = (state, action) => {
		switch (action.type) {
			case "SET_ASSESSMENTS":
				return action.payload;
			case "ADD_ASSESSMENT":
				return [...state, action.payload];
			case "UPDATE_ASSESSMENT":
				return state.map((assess) => (assess[0] === action.payload[0] ? action.payload : assess));
			case "REMOVE_ASSESSMENT":
				return state.filter((assess) => assess[0] !== action.payload);
			default:
				return state;
		}
	};

	const initialModules = [
		[
			"CS101",
			"Introduction to Computer Science",
			"Dr. Smith",
			"Prof. Johnson",
			initialAssessments.map((assess) => assess).filter((assess) => assess[1] === "CS101"),
		],
		[
			"MA202",
			"Advanced Mathematics",
			"Dr. Brown",
			"Dr. Davis",
			initialAssessments.map((assess) => assess).filter((assess) => assess[1] === "MA202"),
		],
		[
			"PH303",
			"Physics III",
			"Dr. Wilson",
			"Prof. Taylor",
			initialAssessments.map((assess) => assess).filter((assess) => assess[1] === "PH303"),
		],
		[
			"EN404",
			"English Literature",
			"Dr. Moore",
			"Prof. Anderson",
			initialAssessments.map((assess) => assess).filter((assess) => assess[1] === "EN404"),
		],
	];
	console.log(initialModules);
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

	const [user, userDispatch] = useReducer(userReducer, dataUser)
	const [modules, dispatch] = useReducer(moduleReducer, initialModules);
	const [assessments, dispatchAssessments] = useReducer(assessmentReducer, initialAssessments);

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
		userDispatch(user, { type: "SET_USER", payload: data.user });
		setErrorMessage("");
		if (user.modules) {
			dispatch({ type: "SET_MODULES", payload: data.user.modules });
		}
		nav("/");
		localStorage.setItem("token", data.token);
		localStorage.setItem("user", JSON.stringify(data.user));
	};



	// axios based auth handler
	const client = {
		getModule: (id) => authorisedRequest(`/modules/${id}`, "GET"),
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
		importModules: (formData) =>
			axios({
				method: "POST",
				url: `${BASE_URL}/api/modules/import`,
				data: formData,
				headers: {
					"Content-Type": "multipart/form-data",
				},
			}),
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
			{/* custom styles file */}
			<link rel={"stylesheet"} href={"/css/styles.css"} />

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

				{ user && user.role === "module-lead" && (
				<>
				<Link
					style={{ marginLeft: "auto", textDecoration: "none", borderRadius: "12px", marginRight: "1vw" }}
					to={"module/add"}
				>
					<Button variant={"flat"} type={"button"}>
						Add Module
					</Button>
				</Link>
				<Link
					style={{ textDecoration: "none", borderRadius: "12px", marginRight: "2vw" }}
					to={"module/import"}
				>
					<Button variant={"flat"} type={"button"}>
						Import CSV
					</Button>
				</Link>
				</>
				)}

				<div className={"dropdown opt-drop"}>
					<p style={{justifySelf: "center", margin: 0}}>Options</p>
					<i className={"arrow"}></i>
					<div className={"dropdown-content"}>
						<Link
							className={"dropdown-btn"}
							style={{marginLeft: "auto", textDecoration: "none", borderRadius: "12px"}}
							to={"/about-us"}
						>

							<Button variant={"flat"} className={"ddb"} type="button">
								About Us
							</Button>
						</Link>

						<Link
							className={"dropdown-btn"}
							style={{marginLeft: "auto", textDecoration: "none", borderRadius: "12px"}}
							to={"/help"}
						>

							<Button variant={"flat"} className={"ddb"} type="button" /*disabled={token === ""}*/>
								Help
							</Button>
						</Link>

						{user && (
							<Link to={"/"}
								  className={"dropdown-btn"}
								  style={{textDecoration: "none", borderRadius: "12px"}}
							>
								<Button
									variant={"flat"}
									className={"ddb"}
									onClick={logout}
									disabled={token === ""}
								>
									Logout
								</Button>
							</Link>
						)}
					</div>
				</div>
			</Navbar>

			{/* Error message alert box */}
			{errorMessage !== "" && (
				<Alert className='content' variant='danger'>
					{errorMessage}
				</Alert>
			)}

			{/* User Context allows passing user data through stack without needing props */}
			<UserContext value={user}>
				<UserDispatchContext value={userReducer}>
					{/* Module Context allows passing modules through stack without needing props */}
					<ModuleContext value={modules}>
						{/* Module Dispatch Context allows passing module edit functions through stack without needing props */}
						<ModuleDispatchContext value={moduleReducer}>
							<AssessmentContext value={assessments}>
								<AssessmentDispatchContext value={dispatchAssessments}>
									{/* Checks whether to use authenticated routes or not */}
									{token === "" ? (
										<UnauthedRoutes client={client} />
									) : (
										<AuthedRoutes user={user} client={client} logout={logout} />
									)}
								</AssessmentDispatchContext>
							</AssessmentContext>
						</ModuleDispatchContext>
					</ModuleContext>
				</UserDispatchContext>
			</UserContext>
		</Container>
	);
};

export default App;
