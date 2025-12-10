import { Button } from "react-bootstrap";
import { Route, Routes } from "react-router-dom";

import NotFound from "./NotFound.jsx";
import Home from "./Home.jsx";

const AuthedRoutes = ({ logout }) => {
	/**
	 * This code contains all the routes available to authenticated users. 
	 */
	return (
		<div className="content">
			<Button variant="flat" onClick={logout}>
				Logout
			</Button>
			<Routes>
				<Route path={"/"} element={<Home />} />
				<Route path="*" element={<NotFound />} />
			</Routes>
		</div>
	);
};

export default AuthedRoutes;
