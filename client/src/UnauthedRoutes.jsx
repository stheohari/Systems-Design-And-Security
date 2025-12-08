import { Route, Routes } from "react-router-dom";

import LoginForm from "./LoginForm.jsx";
import AddModule from "./AddModule.jsx";
import RegisterForm from "./RegisterForm.jsx";
import NotFound from "./NotFound.jsx";
import Home from "./Home.jsx";
import ModuleView from "./moduleViews/ModuleView.jsx";
import ModuleEdit from "./moduleViews/ModuleEdit.jsx";
import AssessmentView from "./assessmentViews/AssessmentView.jsx";
import AssessmentEdit from "./assessmentViews/AssessmentEdit.jsx";
import AboutUs from "./navbarViews/AboutUs.jsx";
import Help from "./navbarViews/Help.jsx";

// Routes which can be accessed without authentication
const UnauthedRoutes = ({ client }) => {
	return (
		<Routes>
			{/*<Route path="/" element={<LoginForm client={client} />} />*/}
			{/* TODO:: MOVE NECESSARY ROUTES TO AUTHED ONCE API AUTH WORKING */}
			<Route path={"/"} element={<Home />} />
			<Route path={"module/add"} element={<ModuleEdit isNew={true} />} />
			<Route path={"module/:code"} element={<ModuleView />} />
			<Route path={"module/:code/edit"} element={<ModuleEdit />} />
			<Route path={"module/:code/assessment/:index"} element={<AssessmentView />} />
			<Route path={"module/:code/assessment/:index/edit"} element={<AssessmentEdit />} />
			<Route path={"module/:code/assessment/add"} element={<AssessmentEdit />} />

			<Route path={"signup"} element={<RegisterForm client={client} />} />
			<Route path="*" element={<NotFound />} />

			<Route path={"/about-us"} element={<AboutUs />}></Route>
			<Route path={"/help"} element={<Help />}></Route>
		</Routes>
	);
};

export default UnauthedRoutes;
