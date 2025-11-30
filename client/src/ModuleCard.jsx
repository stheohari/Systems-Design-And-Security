import React from 'react';
import { Button } from 'react-bootstrap';
import {useNavigate} from "react-router-dom";

// card component for displaying module information on home view
const ModuleCard = ({ module }) => {
    const nav = useNavigate();


    return (
        <div className="module-card">
            <h2>{module.title}</h2>
            <p>{module.description}</p>
            {/* link to be replaced with link to module edit/view page once written*/}
            <Button variant={"flat"} onClick={() => nav("/")}/>
        </div>
    );
}

export default ModuleCard;