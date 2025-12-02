import { Route, Routes } from "react-router-dom";

import LoginForm from "./LoginForm.jsx";
import RegisterForm from "./RegisterForm.jsx";
import NotFound from "./NotFound.jsx";
import Home from "./Home.jsx";
import ModuleView from "./ModuleView.jsx";
import ModuleEdit from "./ModuleEdit.jsx";
<<<<<<< Updated upstream
import AssessmentView from "./AssessmentView.jsx";
import AssessmentEdit from "./AssessmentEdit.jsx";
=======
import AddModule from "./AddModule.jsx";
>>>>>>> Stashed changes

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
<<<<<<< Updated upstream
			<Route path={"module/:code/assessment/:index"} element={<AssessmentView />} />
			<Route path={"module/:code/assessment/:index/edit"} element={<AssessmentEdit />} />

=======
			<Route path={"/add-module"} element={<AddModule client={client} />}/>
>>>>>>> Stashed changes
			<Route path={"signup"} element={<RegisterForm client={client} />} />
			<Route path="*" element={<NotFound />} />
		</Routes>
	);
};

export default UnauthedRoutes;
