import ModuleCard from "./ModuleCard.jsx";
import {useContext} from "react";
import {ModuleContext} from "./contexts/ModuleContext.jsx";

// component for home view
const Home = () => {

    const modules = useContext(ModuleContext);

    return (
        <div className={"content"}>
            <h1>Your Modules</h1>
            <div style={{display: 'flex', flexDirection: 'row', justifyContent: 'space-between', flexWrap: 'wrap'}}>
                {modules.map(function(module) {
                    return <ModuleCard key={module.getCode()} code={module.getCode()}/>
                })}
            </div>
        </div>
    );
}

export default Home;