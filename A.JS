(function executeFixScript() {

    var TAG_NAME = "SEM_ASSET";

    // Busca ou cria a tag
    var tagGR = new GlideRecord('label');
    tagGR.addQuery('name', TAG_NAME);
    tagGR.query();

    var tagSysId = '';

    if (tagGR.next()) {
        tagSysId = tagGR.getUniqueValue();
    } else {
        tagGR.initialize();
        tagGR.name = TAG_NAME;
        tagSysId = tagGR.insert();
        gs.info('Tag criada: ' + TAG_NAME);
    }

    var modelGR = new GlideRecord('cmdb_hardware_product_model');
    modelGR.query();
    modelGR.setLimit(1000); // Restricts results to exactly 5 records
    while (modelGR.next()) {

        var assetGA = new GlideAggregate('alm_asset');
        assetGA.addQuery('model', modelGR.getUniqueValue());
        assetGA.addAggregate('COUNT');        // Conta assets
        assetGA.query();

        var totalAssets = 0;

        if (assetGA.next()) {
            totalAssets = parseInt(assetGA.getAggregate('COUNT'), 10);
        }

        if (totalAssets !== 0) {
            continue;
        }

        var duplicateGR = new GlideRecord('cmdb_hardware_product_model');
        duplicateGR.addQuery('name', modelGR.getValue('name'));
        duplicateGR.addQuery('sys_id', '!=', modelGR.getUniqueValue());
        duplicateGR.setLimit(700);
        duplicateGR.query();

        if (!duplicateGR.hasNext()) {
            continue; // não possui duplicado
        }

        var entryGR = new GlideRecord('label_entry');       
        entryGR.addQuery('label', tagSysId);
        entryGR.addQuery('table_key', modelGR.getUniqueValue()); // Verifica se já possui a tag
        entryGR.query();

        if (!entryGR.next()) {

            entryGR.initialize();
            entryGR.label = tagSysId;
            entryGR.table = 'cmdb_hardware_product_model';
            entryGR.table_key = modelGR.getUniqueValue();
            //entryGR.insert();

            gs.info(
                'Tag adicionada ao modelo duplicado sem assets: ' +
                modelGR.getValue('name') +
                ' (' + modelGR.getUniqueValue() + ')'
            );
        }
    }

    gs.info('Processo finalizado.');

})();