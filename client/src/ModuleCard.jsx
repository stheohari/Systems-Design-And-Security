import React from 'react';
import { Card, Button } from 'react-bootstrap';
import { ModuleContext } from "./contexts/ModuleContext.jsx";
import {Link} from "react-router-dom";

// card component for displaying module information on home view
const ModuleCard = ({ code }) => {

    const module = React.useContext(ModuleContext).find(mod => mod.getCode() === code);

    return (
        <Card className={"card"} style={{ width: '20vw', marginBottom: '1rem', padding: '1%', display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
            <h2 className={"card-title"}>{module.getTitle()}</h2>
            <p className={"card-text"}>{module.getDescription()}</p>

            <Link to={"module/" + module.getCode()} style={{alignSelf: "center"}}>
                <Button variant={"flat"}>Manage</Button>
            </Link>
        </Card>
    );
}

export default ModuleCard;