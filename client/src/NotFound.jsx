import { Link } from "react-router-dom";

const NotFound = () => {
    return (
        <div className={"content"}>
            <h1>The page you're looking for page couldn't be found - where did you put it last?</h1>
            <p>Click <Link to={"/"}>here</Link> to go home</p>
        </div>
    );
};

export default NotFound;