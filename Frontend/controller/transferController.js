angular.module("walletApp").controller("transferController", ["$scope", "httpService", function ($scope, httpService) {

    $scope.coins = [];
    $scope.transfer_to = "";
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

    $scope.transfer = function () {
        httpService.post("/transfer", {
            transfer_to: $scope.transfer_to,
            coin_id: $scope.coin_id,
            amount: $scope.amount
        }).then(function (response) {
            alert("Transfer successful");
        });
    };
}]);