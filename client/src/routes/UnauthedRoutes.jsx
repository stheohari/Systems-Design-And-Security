import { Route, Routes } from "react-router-dom";

import LoginForm from "../LoginForm.jsx";
import NotFound from "../NotFound.jsx";
import Home from "../Home.jsx";
import ModuleView from "../moduleViews/ModuleView.jsx";
import ModuleEdit from "../moduleViews/ModuleEdit.jsx";
import AssessmentView from "../assessmentViews/AssessmentView.jsx";
import AssessmentEdit from "../assessmentViews/AssessmentEdit.jsx";
import AboutUs from "../navbarViews/AboutUs.jsx";
import Help from "../navbarViews/Help.jsx";
import PasswordChangeForm from "../PasswordChangeForm.jsx";

// Routes which can be accessed without authentication
const UnauthedRoutes = ({ client, user }) => {
	return (
		<Routes>
			{/* TODO unauthorised routes */}
			<Route path="/" element={<LoginForm client={client} />} />

			<Route path={"/about-us"} element={<AboutUs />}></Route>
			<Route path={"/help"} element={<Help />}></Route>

			<Route path="*" element={<NotFound />} />
		</Routes>
	);
};

export default UnauthedRoutes;
