import { Route, Routes } from "react-router-dom";

import LoginForm from "../LoginForm.jsx";
import AddModule from "../moduleViews/AddModule.jsx";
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
			{/* TODO:: REMOVE BELOW ROUTES ONCE API AUTH WORKING */}
			<Route path={"/"} element={<Home />} />

			{/* Module View Routes - :code is module id/code */}
			{/*<Route path={"module/add"} element={<ModuleEdit />} />*/}
			<Route path={"module/add"} element={<AddModule client={client} user={user}/>} />

			<Route path={"module/:code"} element={<ModuleView />} />
			<Route path={"module/:code/edit"} element={<ModuleEdit />} />

			{/* Assessment View Routes - :code still module code, :index is assessment id/code */}
			<Route path={"module/:code/assessment/add"} element={<AssessmentEdit />} />
			<Route path={"module/:code/assessment/:index"} element={<AssessmentView />} />
			<Route path={"module/:code/assessment/:index/edit"} element={<AssessmentEdit />} />

			<Route path={"change-password"} element={<PasswordChangeForm client={client} />} />

			<Route path={"/about-us"} element={<AboutUs />}></Route>
			<Route path={"/help"} element={<Help />}></Route>

			{/* TODO unauthorised routes */}
			<Route path="/" element={<LoginForm client={client} />} />

			<Route path={"/about-us"} element={<AboutUs />}></Route>
			<Route path={"/help"} element={<Help />}></Route>

			<Route path="*" element={<NotFound />} />
		</Routes>
	);
};

export default UnauthedRoutes;
