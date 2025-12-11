import { Route, Routes } from "react-router-dom";

import NotFound from "../NotFound.jsx";
import Home from "../Home.jsx";
import AssessmentEdit from "../assessmentViews/AssessmentEdit.jsx";
import AssessmentView from "../assessmentViews/AssessmentView.jsx";
import ModuleEdit from "../moduleViews/ModuleEdit.jsx";
import ModuleView from "../moduleViews/ModuleView.jsx";
import AboutUs from "../navbarViews/AboutUs.jsx";
import Help from "../navbarViews/Help.jsx";
import PasswordChangeForm from "../PasswordChangeForm.jsx";

const AuthedRoutes = ({ client, user }) => {
	/**
	 * This code contains all the routes available to authenticated users. 
	 */
	return (
		<div className="content">
			<Routes>
				<Route path={"/"} element={<Home client={client} user={user} />} />

				{/* Module View Routes - :code is module id/code */}
				<Route path={"module/add"} element={<ModuleEdit client={client} user={user} />} />

				<Route path={"module/:code"} element={<ModuleView client={client} user={user} />} />
				<Route path={"module/:code/edit"} element={<ModuleEdit client={client} user={user} />} />

				{/* Assessment View Routes - :code still module code, :index is assessment id/code */}
				<Route path={"module/:code/assessment/add"} element={<AssessmentEdit client={client} user={user} />} />
				<Route path={"module/:code/assessment/:index"} element={<AssessmentView client={client} user={user} />} />
				<Route path={"module/:code/assessment/:index/edit"} element={<AssessmentEdit client={client} user={user} />} />

				<Route path={"change-password"} element={<PasswordChangeForm client={client} user={user} />} />

				<Route path={"/about-us"} element={<AboutUs />}></Route>
				<Route path={"/help"} element={<Help />}></Route>

				<Route path="*" element={<NotFound />} />
			</Routes>
		</div>
	);
};

export default AuthedRoutes;
