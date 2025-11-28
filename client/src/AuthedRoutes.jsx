import { Alert, Button } from "react-bootstrap";
import { Route, Routes } from "react-router-dom";

import NotFound from "./NotFound.jsx";

const AuthedRoutes = ({ logout}) => {

    return (
        <div className="content">
            <Button variant="flat" onClick={logout}>Logout</Button>
            <Routes>
                <Route path="*" element={<NotFound/>} />
            </Routes>
        </div>
    );
};

export default AuthedRoutes;