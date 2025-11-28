
import { Route, Routes } from "react-router-dom";

import LoginForm from "./LoginForm.jsx";
import RegisterForm from "./RegisterForm.jsx";
import NotFound from "./NotFound.jsx";
import Home from "./Home.jsx";

// Routes which can be accessed without authentication - have added home view for testing as api not working yet
const UnauthedRoutes = ({ client }) => {

    return (
        <Routes>
            {/*<Route path="/" element={<LoginForm client={client} />} />*/}
            <Route path={"/"} element={<Home/>}/>
            <Route path="signup" element={<RegisterForm client={client}/>}/>
            <Route path="*" element={<NotFound/>} />
        </Routes>
    );
};

export default UnauthedRoutes;