angular.module("walletApp").controller("sellController", function ($scope, httpService, $location) {
    $scope.coins = [];
    $scope.amount = "";
    $scope.coinSelection = [];
    $scope.coinSelected = "";
    httpService.getTokensOfUser().then(function (response) {
        $scope.coins = response.data;
        $scope.coinSelection = $scope.coins.assets;
    }).catch(function (error) {
        console.log(error);
        $location.path("/login");
    });
    $scope.sell = function () {
        httpService.sell($scope.coinSelected, $scope.amount)
            .then(function (response) {
                console.log(response.data);
                $location.path("/portfolio");
            })
            .catch(function (error) {
                console.error(error);
            });
    }
})