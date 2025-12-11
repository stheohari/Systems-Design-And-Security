import { Button } from "react-bootstrap";
import { Route, Routes } from "react-router-dom";

import NotFound from "./NotFound.jsx";
import Home from "./Home.jsx";
import CsvUpload from "./moduleViews/CsvUpload.jsx";
import AddModule from "./moduleViews/AddModule.jsx";

const AuthedRoutes = ({ logout, client }) => {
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
				<Route path={"/module/add"} element={<AddModule client={client} />} />
				<Route path={"/module/import"} element={<CsvUpload client={client} />} />
				<Route path="*" element={<NotFound />} />
			</Routes>
		</div>
	);
};

export default AuthedRoutes;
